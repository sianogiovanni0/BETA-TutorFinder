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
}