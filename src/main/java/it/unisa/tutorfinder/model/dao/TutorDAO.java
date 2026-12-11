package it.unisa.tutorfinder.model.dao;

import it.unisa.tutorfinder.model.bean.Tutor;
import it.unisa.tutorfinder.util.PasswordHasher;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class TutorDAO {

    /**
     * Registra un nuovo Tutor eseguendo l'inserimento atomico in Utente e Tutor.
     * Nota: tutor.getPassword() deve contenere la password in chiaro, che viene cifrata qui.
     */
    public boolean doSave(Tutor tutor) throws SQLException {
        String sqlUtente = "INSERT INTO Utente (Nome, Cognome, Email, Password, DataDiNascita, Bio) VALUES (?, ?, ?, ?, ?, ?)";
        String sqlTutor = "INSERT INTO Tutor (IDUtente, TariffaOraria, ModalitaSupportate, MediaValutazione) VALUES (?, ?, ?, ?)";

        Connection con = null;
        PreparedStatement psUtente = null;
        PreparedStatement psTutor = null;
        ResultSet generatedKeys = null;

        try {
            con = ConnectionPool.getConnection();
            con.setAutoCommit(false); // Inizio transazione

            psUtente = con.prepareStatement(sqlUtente, Statement.RETURN_GENERATED_KEYS);
            psUtente.setString(1, tutor.getNome());
            psUtente.setString(2, tutor.getCognome());
            psUtente.setString(3, tutor.getEmail());
            psUtente.setString(4, PasswordHasher.hash(tutor.getPassword()));
            psUtente.setDate(5, tutor.getDataDiNascita());
            psUtente.setString(6, tutor.getBio());

            int rowsUtente = psUtente.executeUpdate();
            if (rowsUtente == 0) {
                con.rollback();
                return false;
            }

            generatedKeys = psUtente.getGeneratedKeys();
            if (generatedKeys.next()) {
                int newId = generatedKeys.getInt(1);
                tutor.setIdUtente(newId);

                psTutor = con.prepareStatement(sqlTutor);
                psTutor.setInt(1, newId);
                psTutor.setBigDecimal(2, tutor.getTariffaOraria());
                psTutor.setString(3, tutor.getModalitaSupportate());
                psTutor.setBigDecimal(4, tutor.getMediaValutazione() != null ? tutor.getMediaValutazione() : BigDecimal.ZERO);

                int rowsTutor = psTutor.executeUpdate();
                if (rowsTutor == 0) {
                    con.rollback();
                    return false;
                }
            } else {
                con.rollback();
                return false;
            }

            con.commit(); // Conferma transazione
            return true;

        } catch (SQLException e) {
            if (con != null) {
                con.rollback();
            }
            throw e;
        } finally {
            if (generatedKeys != null) generatedKeys.close();
            if (psTutor != null) psTutor.close();
            if (psUtente != null) psUtente.close();
            if (con != null) {
                con.setAutoCommit(true);
                ConnectionPool.releaseConnection(con);
            }
        }
    }

    /**
     * Recupera un Tutor completo (dati Utente + dati Tutor) tramite IDUtente.
     */
    public Tutor doRetrieveByKey(int idUtente) throws SQLException {
        String sql = "SELECT u.IDUtente, u.Nome, u.Cognome, u.Email, u.Password, u.DataDiNascita, u.Bio, " +
                "t.TariffaOraria, t.ModalitaSupportate, t.MediaValutazione " +
                "FROM Utente u JOIN Tutor t ON u.IDUtente = t.IDUtente " +
                "WHERE u.IDUtente = ?";

        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            con = ConnectionPool.getConnection();
            ps = con.prepareStatement(sql);
            ps.setInt(1, idUtente);
            rs = ps.executeQuery();

            if (rs.next()) {
                Tutor t = extractTutorFromResultSet(rs);
                t.setMaterieInsegnate(recuperaNomiMaterie(con, t.getIdUtente()));
                return t;
            }
            return null;
        } finally {
            if (rs != null) rs.close();
            if (ps != null) ps.close();
            ConnectionPool.releaseConnection(con);
        }
    }

    /**
     * Recupera tutti i Tutor registrati, ordinati per valutazione decrescente.
     */
    public List<Tutor> doRetrieveAll() throws SQLException {
        String sql = "SELECT u.IDUtente, u.Nome, u.Cognome, u.Email, u.Password, u.DataDiNascita, u.Bio, " +
                "t.TariffaOraria, t.ModalitaSupportate, t.MediaValutazione " +
                "FROM Utente u JOIN Tutor t ON u.IDUtente = t.IDUtente " +
                "ORDER BY t.MediaValutazione DESC";

        List<Tutor> lista = new ArrayList<>();
        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            con = ConnectionPool.getConnection();
            ps = con.prepareStatement(sql);
            rs = ps.executeQuery();

            while (rs.next()) {
                Tutor t = extractTutorFromResultSet(rs);
                t.setMaterieInsegnate(recuperaNomiMaterie(con, t.getIdUtente()));
                lista.add(t);
            }
            return lista;
        } finally {
            if (rs != null) rs.close();
            if (ps != null) ps.close();
            ConnectionPool.releaseConnection(con);
        }
    }

    /**
     * Ricerca dinamica dei Tutor filtrando per materia (opzionale), modalità (opzionale) e tariffa massima (opzionale).
     * Passare null o stringa vuota per i filtri non selezionati.
     */
    public List<Tutor> doSearch(Integer idMateria, String modalita, BigDecimal tariffaMax) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT DISTINCT u.IDUtente, u.Nome, u.Cognome, u.Email, u.Password, u.DataDiNascita, u.Bio, " +
                        "t.TariffaOraria, t.ModalitaSupportate, t.MediaValutazione " +
                        "FROM Utente u JOIN Tutor t ON u.IDUtente = t.IDUtente "
        );

        if (idMateria != null && idMateria > 0) {
            sql.append("JOIN Insegnare i ON t.IDUtente = i.IDTutor ");
        }

        sql.append("WHERE 1=1 ");

        List<Object> params = new ArrayList<>();

        if (idMateria != null && idMateria > 0) {
            sql.append("AND i.IDMateria = ? ");
            params.add(idMateria);
        }

        if (modalita != null && !modalita.trim().isEmpty() && !modalita.equalsIgnoreCase("Tutte")) {
            // Se l'utente cerca 'Online' o 'In Presenza', include anche i tutor che offrono 'Entrambe'
            sql.append("AND (t.ModalitaSupportate = ? OR t.ModalitaSupportate = 'Entrambe') ");
            params.add(modalita);
        }

        if (tariffaMax != null && tariffaMax.compareTo(BigDecimal.ZERO) > 0) {
            sql.append("AND t.TariffaOraria <= ? ");
            params.add(tariffaMax);
        }

        sql.append("ORDER BY t.MediaValutazione DESC");

        List<Tutor> risultati = new ArrayList<>();
        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            con = ConnectionPool.getConnection();
            ps = con.prepareStatement(sql.toString());

            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }

            rs = ps.executeQuery();
            while (rs.next()) {
                Tutor t = extractTutorFromResultSet(rs);
                t.setMaterieInsegnate(recuperaNomiMaterie(con, t.getIdUtente()));
                risultati.add(t);
            }
            return risultati;
        } finally {
            if (rs != null) rs.close();
            if (ps != null) ps.close();
            ConnectionPool.releaseConnection(con);
        }
    }

    /**
     * Ricerca estesa per CercaTutorServlet: include filtro di default sul Corso di Laurea
     * del richiedente, ricerca testuale (keyword) e ordinamento.
     */
    public List<Tutor> cercaTutor(String corsoDiLaureaDefault,
                                  Integer idMateria,
                                  String keyword,
                                  String modalita,
                                  BigDecimal tariffaMax,
                                  String ordinamento) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT DISTINCT u.IDUtente, u.Nome, u.Cognome, u.Email, u.Password, u.DataDiNascita, u.Bio, " +
                        "t.TariffaOraria, t.ModalitaSupportate, t.MediaValutazione " +
                        "FROM Utente u JOIN Tutor t ON u.IDUtente = t.IDUtente " +
                        "LEFT JOIN Insegnare i ON t.IDUtente = i.IDTutor " +
                        "LEFT JOIN Materia m ON i.IDMateria = m.IDMateria " +
                        "WHERE 1=1 "
        );

        List<Object> params = new ArrayList<>();

        if (corsoDiLaureaDefault != null && !corsoDiLaureaDefault.trim().isEmpty()) {
            sql.append("AND LOWER(m.CorsoDiLaurea) LIKE ? ");
            params.add("%" + corsoDiLaureaDefault.trim().toLowerCase() + "%");
        }

        if (idMateria != null && idMateria > 0) {
            sql.append("AND m.IDMateria = ? ");
            params.add(idMateria);
        }

        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append("AND (LOWER(u.Nome) LIKE ? OR LOWER(u.Cognome) LIKE ? OR LOWER(m.NomeMateria) LIKE ? OR LOWER(u.Bio) LIKE ?) ");
            String kw = "%" + keyword.trim().toLowerCase() + "%";
            params.add(kw);
            params.add(kw);
            params.add(kw);
            params.add(kw);
        }

        if (modalita != null && !modalita.trim().isEmpty() && !modalita.equalsIgnoreCase("Tutte")) {
            sql.append("AND (t.ModalitaSupportate = ? OR t.ModalitaSupportate = 'Entrambe') ");
            params.add(modalita);
        }

        if (tariffaMax != null && tariffaMax.compareTo(BigDecimal.ZERO) > 0) {
            sql.append("AND t.TariffaOraria <= ? ");
            params.add(tariffaMax);
        }

        if ("tariffa_asc".equals(ordinamento)) {
            sql.append("ORDER BY t.TariffaOraria ASC");
        } else if ("tariffa_desc".equals(ordinamento)) {
            sql.append("ORDER BY t.TariffaOraria DESC");
        } else {
            sql.append("ORDER BY t.MediaValutazione DESC, u.Cognome ASC");
        }

        List<Tutor> risultati = new ArrayList<>();
        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            con = ConnectionPool.getConnection();
            ps = con.prepareStatement(sql.toString());

            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }

            rs = ps.executeQuery();
            while (rs.next()) {
                Tutor t = extractTutorFromResultSet(rs);
                t.setMaterieInsegnate(recuperaNomiMaterie(con, t.getIdUtente()));
                risultati.add(t);
            }
            return risultati;
        } finally {
            if (rs != null) rs.close();
            if (ps != null) ps.close();
            ConnectionPool.releaseConnection(con);
        }
    }

    /**
     * Aggiorna i dettagli professionali del Tutor.
     */
    public boolean doUpdate(Tutor tutor) throws SQLException {
        String sql = "UPDATE Tutor SET TariffaOraria = ?, ModalitaSupportate = ? WHERE IDUtente = ?";
        Connection con = null;
        PreparedStatement ps = null;

        try {
            con = ConnectionPool.getConnection();
            ps = con.prepareStatement(sql);
            ps.setBigDecimal(1, tutor.getTariffaOraria());
            ps.setString(2, tutor.getModalitaSupportate());
            ps.setInt(3, tutor.getIdUtente());

            return ps.executeUpdate() > 0;
        } finally {
            if (ps != null) ps.close();
            ConnectionPool.releaseConnection(con);
        }
    }

    /**
     * Ricalcola e aggiorna la MediaValutazione del Tutor usando la vista Vista_Media_Tutor.
     */
    public boolean aggiornaMediaValutazione(int idTutor) throws SQLException {
        String sql = "UPDATE Tutor t " +
                "JOIN Vista_Media_Tutor v ON t.IDUtente = v.IDTutor " +
                "SET t.MediaValutazione = v.MediaCalcolata " +
                "WHERE t.IDUtente = ?";
        Connection con = null;
        PreparedStatement ps = null;

        try {
            con = ConnectionPool.getConnection();
            ps = con.prepareStatement(sql);
            ps.setInt(1, idTutor);

            return ps.executeUpdate() > 0;
        } finally {
            if (ps != null) ps.close();
            ConnectionPool.releaseConnection(con);
        }
    }

    /**
     * Helper privato che riusa la stessa connessione aperta per caricare le materie del tutor.
     */
    private List<String> recuperaNomiMaterie(Connection con, int idTutor) throws SQLException {
        String sql = "SELECT m.NomeMateria FROM Materia m " +
                "JOIN Insegnare i ON m.IDMateria = i.IDMateria " +
                "WHERE i.IDTutor = ? ORDER BY m.NomeMateria ASC";
        List<String> materie = new ArrayList<>();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idTutor);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    materie.add(rs.getString("NomeMateria"));
                }
            }
        }
        return materie;
    }

    private Tutor extractTutorFromResultSet(ResultSet rs) throws SQLException {
        Tutor t = new Tutor();
        t.setIdUtente(rs.getInt("IDUtente"));
        t.setNome(rs.getString("Nome"));
        t.setCognome(rs.getString("Cognome"));
        t.setEmail(rs.getString("Email"));
        t.setPassword(rs.getString("Password"));
        t.setDataDiNascita(rs.getDate("DataDiNascita"));
        t.setBio(rs.getString("Bio"));
        t.setTariffaOraria(rs.getBigDecimal("TariffaOraria"));
        t.setModalitaSupportate(rs.getString("ModalitaSupportate"));
        t.setMediaValutazione(rs.getBigDecimal("MediaValutazione"));
        return t;
    }
}