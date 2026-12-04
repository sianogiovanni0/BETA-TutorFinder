package it.unisa.tutorfinder.model.dao;

import it.unisa.tutorfinder.model.bean.Utente;
import it.unisa.tutorfinder.util.PasswordHasher;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UtenteDAO {

    /**
     * Recupera un utente tramite ID.
     */
    public Utente doRetrieveByKey(int idUtente) throws SQLException {
        String sql = "SELECT IDUtente, Nome, Cognome, Email, Password, DataDiNascita, Bio FROM Utente WHERE IDUtente = ?";
        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            con = ConnectionPool.getConnection();
            ps = con.prepareStatement(sql);
            ps.setInt(1, idUtente);
            rs = ps.executeQuery();

            if (rs.next()) {
                return extractUtenteFromResultSet(rs);
            }
            return null;
        } finally {
            if (rs != null) rs.close();
            if (ps != null) ps.close();
            ConnectionPool.releaseConnection(con);
        }
    }

    /**
     * Recupera un utente tramite Email (utile per verificare se l'email è già registrata).
     */
    public Utente doRetrieveByEmail(String email) throws SQLException {
        String sql = "SELECT IDUtente, Nome, Cognome, Email, Password, DataDiNascita, Bio FROM Utente WHERE Email = ?";
        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            con = ConnectionPool.getConnection();
            ps = con.prepareStatement(sql);
            ps.setString(1, email);
            rs = ps.executeQuery();

            if (rs.next()) {
                return extractUtenteFromResultSet(rs);
            }
            return null;
        } finally {
            if (rs != null) rs.close();
            if (ps != null) ps.close();
            ConnectionPool.releaseConnection(con);
        }
    }

    /**
     * Autentica un utente verificando email e password in chiaro rispetto all'hash salvato.
     */
    public Utente doRetrieveByEmailAndPassword(String email, String plainPassword) throws SQLException {
        Utente utente = doRetrieveByEmail(email);
        if (utente != null && PasswordHasher.verify(plainPassword, utente.getPassword())) {
            return utente;
        }
        return null;
    }

    /**
     * Aggiorna i dati anagrafici base di un utente (esclusa la password).
     */
    public boolean doUpdate(Utente utente) throws SQLException {
        String sql = "UPDATE Utente SET Nome = ?, Cognome = ?, Email = ?, DataDiNascita = ?, Bio = ? WHERE IDUtente = ?";
        Connection con = null;
        PreparedStatement ps = null;

        try {
            con = ConnectionPool.getConnection();
            ps = con.prepareStatement(sql);
            ps.setString(1, utente.getNome());
            ps.setString(2, utente.getCognome());
            ps.setString(3, utente.getEmail());
            ps.setDate(4, utente.getDataDiNascita());
            ps.setString(5, utente.getBio());
            ps.setInt(6, utente.getIdUtente());

            return ps.executeUpdate() > 0;
        } finally {
            if (ps != null) ps.close();
            ConnectionPool.releaseConnection(con);
        }
    }

    /**
     * Aggiorna esclusivamente la password di un utente (cifrandola in SHA-256).
     */
    public boolean doUpdatePassword(int idUtente, String newPlainPassword) throws SQLException {
        String sql = "UPDATE Utente SET Password = ? WHERE IDUtente = ?";
        Connection con = null;
        PreparedStatement ps = null;

        try {
            con = ConnectionPool.getConnection();
            ps = con.prepareStatement(sql);
            ps.setString(1, PasswordHasher.hash(newPlainPassword));
            ps.setInt(2, idUtente);

            return ps.executeUpdate() > 0;
        } finally {
            if (ps != null) ps.close();
            ConnectionPool.releaseConnection(con);
        }
    }

    /**
     * Elimina un utente (grazie a ON DELETE CASCADE elimina anche il record in Richiedente o Tutor).
     */
    public boolean doDelete(int idUtente) throws SQLException {
        String sql = "DELETE FROM Utente WHERE IDUtente = ?";
        Connection con = null;
        PreparedStatement ps = null;

        try {
            con = ConnectionPool.getConnection();
            ps = con.prepareStatement(sql);
            ps.setInt(1, idUtente);

            return ps.executeUpdate() > 0;
        } finally {
            if (ps != null) ps.close();
            ConnectionPool.releaseConnection(con);
        }
    }

    private Utente extractUtenteFromResultSet(ResultSet rs) throws SQLException {
        Utente u = new Utente();
        u.setIdUtente(rs.getInt("IDUtente"));
        u.setNome(rs.getString("Nome"));
        u.setCognome(rs.getString("Cognome"));
        u.setEmail(rs.getString("Email"));
        u.setPassword(rs.getString("Password"));
        u.setDataDiNascita(rs.getDate("DataDiNascita"));
        u.setBio(rs.getString("Bio"));
        return u;
    }
}