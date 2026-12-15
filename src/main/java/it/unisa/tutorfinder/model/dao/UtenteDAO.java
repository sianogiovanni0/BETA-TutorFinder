package it.unisa.tutorfinder.model.dao;

import it.unisa.tutorfinder.model.bean.Richiedente;
import it.unisa.tutorfinder.model.bean.Tutor;
import it.unisa.tutorfinder.model.bean.Utente;
import it.unisa.tutorfinder.util.PasswordHasher;

import java.sql.*;

public class UtenteDAO {
    /**
     * Aggiorna la password cifrata di un utente identificato tramite E-mail.
     */
    public boolean aggiornaPasswordByEmail(String email, String nuovaPasswordHash) throws SQLException {
        String sql = "UPDATE Utente SET Password = ? WHERE Email = ?";
        Connection con = null;
        PreparedStatement ps = null;
        try {
            con = ConnectionPool.getConnection();
            ps = con.prepareStatement(sql);
            ps.setString(1, nuovaPasswordHash);
            ps.setString(2, email);
            return ps.executeUpdate() > 0;
        } finally {
            if (ps != null) ps.close();
            ConnectionPool.releaseConnection(con);
        }
    }

    /**
     * Verifica se un'email è già presente nella tabella Utente.
     */
    public boolean emailEsistente(String email) throws SQLException {
        String sql = "SELECT IDUtente FROM Utente WHERE Email = ?";
        try (Connection con = ConnectionPool.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /**
     * Registra un Richiedente in transazione (Utente + Richiedente).
     */
    public boolean registraRichiedente(Richiedente r) throws SQLException {
        String sqlUtente = "INSERT INTO Utente (Nome, Cognome, Email, Password, DataDiNascita, Bio) VALUES (?, ?, ?, ?, ?, ?)";
        String sqlRichiedente = "INSERT INTO Richiedente (IDUtente, AnnoIscrizione, CorsoDiLaurea) VALUES (?, ?, ?)";

        Connection con = null;
        try {
            con = ConnectionPool.getConnection();
            con.setAutoCommit(false);

            int idGenerato = -1;
            try (PreparedStatement psUtente = con.prepareStatement(sqlUtente, Statement.RETURN_GENERATED_KEYS)) {
                psUtente.setString(1, r.getNome());
                psUtente.setString(2, r.getCognome());
                psUtente.setString(3, r.getEmail());
                psUtente.setString(4, r.getPassword());
                psUtente.setDate(5, r.getDataDiNascita());
                if (r.getBio() != null && !r.getBio().trim().isEmpty()) {
                    psUtente.setString(6, r.getBio().trim());
                } else {
                    psUtente.setNull(6, Types.VARCHAR);
                }

                if (psUtente.executeUpdate() == 0) {
                    con.rollback();
                    return false;
                }

                try (ResultSet keys = psUtente.getGeneratedKeys()) {
                    if (keys.next()) {
                        idGenerato = keys.getInt(1);
                    } else {
                        con.rollback();
                        return false;
                    }
                }
            }

            try (PreparedStatement psRic = con.prepareStatement(sqlRichiedente)) {
                psRic.setInt(1, idGenerato);
                psRic.setInt(2, r.getAnnoIscrizione());
                psRic.setString(3, r.getCorsoDiLaurea());

                if (psRic.executeUpdate() == 0) {
                    con.rollback();
                    return false;
                }
            }

            con.commit();
            r.setIdUtente(idGenerato);
            return true;

        } catch (SQLException e) {
            if (con != null) con.rollback();
            throw e;
        } finally {
            if (con != null) {
                con.setAutoCommit(true);
                con.close();
            }
        }
    }

    /**
     * Registra un Tutor in transazione (Utente + Tutor).
     */
    public boolean registraTutor(Tutor t) throws SQLException {
        String sqlUtente = "INSERT INTO Utente (Nome, Cognome, Email, Password, DataDiNascita, Bio) VALUES (?, ?, ?, ?, ?, ?)";
        String sqlTutor = "INSERT INTO Tutor (IDUtente, TariffaOraria, ModalitaSupportate) VALUES (?, ?, ?)";

        Connection con = null;
        try {
            con = ConnectionPool.getConnection();
            con.setAutoCommit(false);

            int idGenerato = -1;
            try (PreparedStatement psUtente = con.prepareStatement(sqlUtente, Statement.RETURN_GENERATED_KEYS)) {
                psUtente.setString(1, t.getNome());
                psUtente.setString(2, t.getCognome());
                psUtente.setString(3, t.getEmail());
                psUtente.setString(4, t.getPassword());
                psUtente.setDate(5, t.getDataDiNascita());
                if (t.getBio() != null && !t.getBio().trim().isEmpty()) {
                    psUtente.setString(6, t.getBio().trim());
                } else {
                    psUtente.setNull(6, Types.VARCHAR);
                }

                if (psUtente.executeUpdate() == 0) {
                    con.rollback();
                    return false;
                }

                try (ResultSet keys = psUtente.getGeneratedKeys()) {
                    if (keys.next()) {
                        idGenerato = keys.getInt(1);
                    } else {
                        con.rollback();
                        return false;
                    }
                }
            }

            try (PreparedStatement psTutor = con.prepareStatement(sqlTutor)) {
                psTutor.setInt(1, idGenerato);
                psTutor.setBigDecimal(2, t.getTariffaOraria());
                psTutor.setString(3, t.getModalitaSupportate());

                if (psTutor.executeUpdate() == 0) {
                    con.rollback();
                    return false;
                }
            }

            con.commit();
            t.setIdUtente(idGenerato);
            return true;

        } catch (SQLException e) {
            if (con != null) con.rollback();
            throw e;
        } finally {
            if (con != null) {
                con.setAutoCommit(true);
                con.close();
            }
        }
    }

    /**
     * Autentica l'utente verificando la password con PasswordHasher.verify
     * e restituisce l'istanza specifica (Richiedente o Tutor).
     */
    public Utente doLogin(String email, String plainPassword) throws SQLException {
        String sql = "SELECT u.*, " +
                "r.AnnoIscrizione, r.CorsoDiLaurea, " +
                "t.TariffaOraria, t.ModalitaSupportate, t.MediaValutazione " +
                "FROM Utente u " +
                "LEFT JOIN Richiedente r ON u.IDUtente = r.IDUtente " +
                "LEFT JOIN Tutor t ON u.IDUtente = t.IDUtente " +
                "WHERE u.Email = ?";

        try (Connection con = ConnectionPool.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, email);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }

                String storedHash = rs.getString("Password");
                if (!PasswordHasher.verify(plainPassword, storedHash)) {
                    return null;
                }

                if (rs.getString("CorsoDiLaurea") != null) {
                    return new Richiedente(
                            rs.getInt("IDUtente"),
                            rs.getString("Nome"),
                            rs.getString("Cognome"),
                            rs.getString("Email"),
                            storedHash,
                            rs.getDate("DataDiNascita"),
                            rs.getString("Bio"),
                            rs.getInt("AnnoIscrizione"),
                            rs.getString("CorsoDiLaurea")
                    );
                }

                if (rs.getString("ModalitaSupportate") != null) {
                    return new Tutor(
                            rs.getInt("IDUtente"),
                            rs.getString("Nome"),
                            rs.getString("Cognome"),
                            rs.getString("Email"),
                            storedHash,
                            rs.getDate("DataDiNascita"),
                            rs.getString("Bio"),
                            rs.getBigDecimal("TariffaOraria"),
                            rs.getString("ModalitaSupportate"),
                            rs.getBigDecimal("MediaValutazione")
                    );
                }
            }
        }
        return null;
    }
    /**
     * Servizio: SelezionaProfiloUtente
     * Recupera il profilo completo (Richiedente o Tutor) dato il suo IDUtente.
     */
    public Utente selezionaProfiloUtente(int idUtente) throws SQLException {
        String sql = "SELECT u.*, " +
                "r.AnnoIscrizione, r.CorsoDiLaurea, " +
                "t.TariffaOraria, t.ModalitaSupportate, t.MediaValutazione " +
                "FROM Utente u " +
                "LEFT JOIN Richiedente r ON u.IDUtente = r.IDUtente " +
                "LEFT JOIN Tutor t ON u.IDUtente = t.IDUtente " +
                "WHERE u.IDUtente = ?";

        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            con = ConnectionPool.getConnection();
            ps = con.prepareStatement(sql);
            ps.setInt(1, idUtente);
            rs = ps.executeQuery();

            if (!rs.next()) {
                return null;
            }

            if (rs.getString("CorsoDiLaurea") != null) {
                return new Richiedente(
                        rs.getInt("IDUtente"),
                        rs.getString("Nome"),
                        rs.getString("Cognome"),
                        rs.getString("Email"),
                        rs.getString("Password"),
                        rs.getDate("DataDiNascita"),
                        rs.getString("Bio"),
                        rs.getInt("AnnoIscrizione"),
                        rs.getString("CorsoDiLaurea")
                );
            }

            if (rs.getString("ModalitaSupportate") != null) {
                return new Tutor(
                        rs.getInt("IDUtente"),
                        rs.getString("Nome"),
                        rs.getString("Cognome"),
                        rs.getString("Email"),
                        rs.getString("Password"),
                        rs.getDate("DataDiNascita"),
                        rs.getString("Bio"),
                        rs.getBigDecimal("TariffaOraria"),
                        rs.getString("ModalitaSupportate"),
                        rs.getBigDecimal("MediaValutazione")
                );
            }
            return null;
        } finally {
            if (rs != null) rs.close();
            if (ps != null) ps.close();
            ConnectionPool.releaseConnection(con);
        }
    }

    /**
     * Verifica se l'email appartiene già a un ALTRO utente (utile in fase di modifica profilo).
     */
    public boolean emailEsistenteAltroUtente(String email, int idUtenteEscluso) throws SQLException {
        String sql = "SELECT IDUtente FROM Utente WHERE Email = ? AND IDUtente <> ?";
        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            con = ConnectionPool.getConnection();
            ps = con.prepareStatement(sql);
            ps.setString(1, email);
            ps.setInt(2, idUtenteEscluso);
            rs = ps.executeQuery();
            return rs.next();
        } finally {
            if (rs != null) rs.close();
            if (ps != null) ps.close();
            ConnectionPool.releaseConnection(con);
        }
    }

    /**
     * Servizio: AggiornaProfiloUtente (caso Richiedente)
     * Aggiorna in transazione i campi di Utente e Richiedente.
     */
    public boolean aggiornaProfiloRichiedente(Richiedente r) throws SQLException {
        String sqlUtente = "UPDATE Utente SET Nome = ?, Cognome = ?, Email = ?, DataDiNascita = ?, Bio = ?, Password = ? WHERE IDUtente = ?";
        String sqlRic = "UPDATE Richiedente SET AnnoIscrizione = ?, CorsoDiLaurea = ? WHERE IDUtente = ?";

        Connection con = null;
        PreparedStatement psUtente = null;
        PreparedStatement psRic = null;

        try {
            con = ConnectionPool.getConnection();
            con.setAutoCommit(false);

            psUtente = con.prepareStatement(sqlUtente);
            psUtente.setString(1, r.getNome());
            psUtente.setString(2, r.getCognome());
            psUtente.setString(3, r.getEmail());
            psUtente.setDate(4, r.getDataDiNascita());
            if (r.getBio() != null && !r.getBio().trim().isEmpty()) {
                psUtente.setString(5, r.getBio().trim());
            } else {
                psUtente.setNull(5, Types.VARCHAR);
            }
            psUtente.setString(6, r.getPassword());
            psUtente.setInt(7, r.getIdUtente());

            if (psUtente.executeUpdate() == 0) {
                con.rollback();
                return false;
            }

            psRic = con.prepareStatement(sqlRic);
            psRic.setInt(1, r.getAnnoIscrizione());
            psRic.setString(2, r.getCorsoDiLaurea());
            psRic.setInt(3, r.getIdUtente());

            if (psRic.executeUpdate() == 0) {
                con.rollback();
                return false;
            }

            con.commit();
            return true;
        } catch (SQLException e) {
            if (con != null) con.rollback();
            throw e;
        } finally {
            if (psRic != null) psRic.close();
            if (psUtente != null) psUtente.close();
            if (con != null) {
                con.setAutoCommit(true);
                ConnectionPool.releaseConnection(con);
            }
        }
    }
    /**
     * Servizio: AggiornaProfiloUtente (caso Tutor)
     * Aggiorna in transazione i dati anagrafici in Utente e i dati professionali in Tutor.
     */
    public boolean aggiornaProfiloTutor(Tutor t) throws SQLException {
        String sqlUtente = "UPDATE Utente SET Nome = ?, Cognome = ?, Email = ?, DataDiNascita = ?, Bio = ?, Password = ? WHERE IDUtente = ?";
        String sqlTutor = "UPDATE Tutor SET TariffaOraria = ?, ModalitaSupportate = ? WHERE IDUtente = ?";

        Connection con = null;
        PreparedStatement psUtente = null;
        PreparedStatement psTutor = null;

        try {
            con = ConnectionPool.getConnection();
            con.setAutoCommit(false);

            psUtente = con.prepareStatement(sqlUtente);
            psUtente.setString(1, t.getNome());
            psUtente.setString(2, t.getCognome());
            psUtente.setString(3, t.getEmail());
            psUtente.setDate(4, t.getDataDiNascita());
            if (t.getBio() != null && !t.getBio().trim().isEmpty()) {
                psUtente.setString(5, t.getBio().trim());
            } else {
                psUtente.setNull(5, Types.VARCHAR);
            }
            psUtente.setString(6, t.getPassword());
            psUtente.setInt(7, t.getIdUtente());

            if (psUtente.executeUpdate() == 0) {
                con.rollback();
                return false;
            }

            psTutor = con.prepareStatement(sqlTutor);
            psTutor.setBigDecimal(1, t.getTariffaOraria());
            psTutor.setString(2, t.getModalitaSupportate());
            psTutor.setInt(3, t.getIdUtente());

            if (psTutor.executeUpdate() == 0) {
                con.rollback();
                return false;
            }

            con.commit();
            return true;
        } catch (SQLException e) {
            if (con != null) con.rollback();
            throw e;
        } finally {
            if (psTutor != null) psTutor.close();
            if (psUtente != null) psUtente.close();
            if (con != null) {
                con.setAutoCommit(true);
                ConnectionPool.releaseConnection(con);
            }
        }
    }
}