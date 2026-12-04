package it.unisa.tutorfinder.model.dao;

import it.unisa.tutorfinder.model.bean.Richiedente;
import it.unisa.tutorfinder.util.PasswordHasher;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class RichiedenteDAO {

    /**
     * Registra un nuovo Richiedente eseguendo l'inserimento atomico in Utente e Richiedente.
     * Nota: rich.getPassword() deve contenere la password in chiaro, che viene cifrata qui.
     */
    public boolean doSave(Richiedente rich) throws SQLException {
        String sqlUtente = "INSERT INTO Utente (Nome, Cognome, Email, Password, DataDiNascita, Bio) VALUES (?, ?, ?, ?, ?, ?)";
        String sqlRichiedente = "INSERT INTO Richiedente (IDUtente, AnnoIscrizione, CorsoDiLaurea) VALUES (?, ?, ?)";

        Connection con = null;
        PreparedStatement psUtente = null;
        PreparedStatement psRichiedente = null;
        ResultSet generatedKeys = null;

        try {
            con = ConnectionPool.getConnection();
            con.setAutoCommit(false); // Inizio transazione

            psUtente = con.prepareStatement(sqlUtente, Statement.RETURN_GENERATED_KEYS);
            psUtente.setString(1, rich.getNome());
            psUtente.setString(2, rich.getCognome());
            psUtente.setString(3, rich.getEmail());
            psUtente.setString(4, PasswordHasher.hash(rich.getPassword()));
            psUtente.setDate(5, rich.getDataDiNascita());
            psUtente.setString(6, rich.getBio());

            int rowsUtente = psUtente.executeUpdate();
            if (rowsUtente == 0) {
                con.rollback();
                return false;
            }

            generatedKeys = psUtente.getGeneratedKeys();
            if (generatedKeys.next()) {
                int newId = generatedKeys.getInt(1);
                rich.setIdUtente(newId);

                psRichiedente = con.prepareStatement(sqlRichiedente);
                psRichiedente.setInt(1, newId);
                psRichiedente.setInt(2, rich.getAnnoIscrizione());
                psRichiedente.setString(3, rich.getCorsoDiLaurea());

                int rowsRich = psRichiedente.executeUpdate();
                if (rowsRich == 0) {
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
            if (psRichiedente != null) psRichiedente.close();
            if (psUtente != null) psUtente.close();
            if (con != null) {
                con.setAutoCommit(true);
                ConnectionPool.releaseConnection(con);
            }
        }
    }

    /**
     * Recupera un Richiedente completo (dati Utente + dati Richiedente) tramite IDUtente.
     */
    public Richiedente doRetrieveByKey(int idUtente) throws SQLException {
        String sql = "SELECT u.IDUtente, u.Nome, u.Cognome, u.Email, u.Password, u.DataDiNascita, u.Bio, " +
                "r.AnnoIscrizione, r.CorsoDiLaurea " +
                "FROM Utente u JOIN Richiedente r ON u.IDUtente = r.IDUtente " +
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
                return extractRichiedenteFromResultSet(rs);
            }
            return null;
        } finally {
            if (rs != null) rs.close();
            if (ps != null) ps.close();
            ConnectionPool.releaseConnection(con);
        }
    }

    /**
     * Recupera tutti i Richiedenti registrati.
     */
    public List<Richiedente> doRetrieveAll() throws SQLException {
        String sql = "SELECT u.IDUtente, u.Nome, u.Cognome, u.Email, u.Password, u.DataDiNascita, u.Bio, " +
                "r.AnnoIscrizione, r.CorsoDiLaurea " +
                "FROM Utente u JOIN Richiedente r ON u.IDUtente = r.IDUtente";

        List<Richiedente> lista = new ArrayList<>();
        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            con = ConnectionPool.getConnection();
            ps = con.prepareStatement(sql);
            rs = ps.executeQuery();

            while (rs.next()) {
                lista.add(extractRichiedenteFromResultSet(rs));
            }
            return lista;
        } finally {
            if (rs != null) rs.close();
            if (ps != null) ps.close();
            ConnectionPool.releaseConnection(con);
        }
    }

    /**
     * Aggiorna i campi specifici del Richiedente (AnnoIscrizione e CorsoDiLaurea).
     */
    public boolean doUpdate(Richiedente rich) throws SQLException {
        String sql = "UPDATE Richiedente SET AnnoIscrizione = ?, CorsoDiLaurea = ? WHERE IDUtente = ?";
        Connection con = null;
        PreparedStatement ps = null;

        try {
            con = ConnectionPool.getConnection();
            ps = con.prepareStatement(sql);
            ps.setInt(1, rich.getAnnoIscrizione());
            ps.setString(2, rich.getCorsoDiLaurea());
            ps.setInt(3, rich.getIdUtente());

            return ps.executeUpdate() > 0;
        } finally {
            if (ps != null) ps.close();
            ConnectionPool.releaseConnection(con);
        }
    }

    private Richiedente extractRichiedenteFromResultSet(ResultSet rs) throws SQLException {
        Richiedente r = new Richiedente();
        r.setIdUtente(rs.getInt("IDUtente"));
        r.setNome(rs.getString("Nome"));
        r.setCognome(rs.getString("Cognome"));
        r.setEmail(rs.getString("Email"));
        r.setPassword(rs.getString("Password"));
        r.setDataDiNascita(rs.getDate("DataDiNascita"));
        r.setBio(rs.getString("Bio"));
        r.setAnnoIscrizione(rs.getInt("AnnoIscrizione"));
        r.setCorsoDiLaurea(rs.getString("CorsoDiLaurea"));
        return r;
    }
}