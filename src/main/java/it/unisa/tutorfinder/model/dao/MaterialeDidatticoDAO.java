package it.unisa.tutorfinder.model.dao;

import it.unisa.tutorfinder.model.bean.MaterialeDidattico;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MaterialeDidatticoDAO {

    /**
     * Registra un nuovo materiale didattico destinato a uno specifico Richiedente.
     */
    public boolean doSave(MaterialeDidattico mat) throws SQLException {
        String sql = "INSERT INTO Materiale_Didattico " +
                "(Titolo, PercorsoFile, Formato, DataCaricamento, IDTutor, IDRichiedente) " +
                "VALUES (?, ?, ?, CURRENT_TIMESTAMP, ?, ?)";
        Connection con = null;
        PreparedStatement ps = null;
        ResultSet generatedKeys = null;

        try {
            con = ConnectionPool.getConnection();
            ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, mat.getTitolo());
            ps.setString(2, mat.getPercorsoFile());
            ps.setString(3, mat.getFormato());
            ps.setInt(4, mat.getIdTutor());
            ps.setInt(5, mat.getIdRichiedente());

            int rows = ps.executeUpdate();
            if (rows > 0) {
                generatedKeys = ps.getGeneratedKeys();
                if (generatedKeys.next()) {
                    mat.setIdMateriale(generatedKeys.getInt(1));
                }
                return true;
            }
            return false;
        } finally {
            if (generatedKeys != null) generatedKeys.close();
            if (ps != null) ps.close();
            ConnectionPool.releaseConnection(con);
        }
    }

    /**
     * Recupera un singolo record di Materiale_Didattico tramite chiave primaria.
     */
    public MaterialeDidattico doRetrieveByKey(int idMateriale) throws SQLException {
        String sql = "SELECT IDMateriale, Titolo, PercorsoFile, Formato, DataCaricamento, IDTutor, IDRichiedente " +
                "FROM Materiale_Didattico WHERE IDMateriale = ?";
        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            con = ConnectionPool.getConnection();
            ps = con.prepareStatement(sql);
            ps.setInt(1, idMateriale);
            rs = ps.executeQuery();

            if (rs.next()) {
                return extractFromResultSet(rs);
            }
            return null;
        } finally {
            if (rs != null) rs.close();
            if (ps != null) ps.close();
            ConnectionPool.releaseConnection(con);
        }
    }

    /**
     * Alias di doRetrieveByKey per compatibilità con le Servlet esistenti.
     */
    public MaterialeDidattico doRetrieveById(int idMateriale) throws SQLException {
        return doRetrieveByKey(idMateriale);
    }

    /**
     * Recupera tutti i materiali didattici presenti nel database.
     */
    public List<MaterialeDidattico> doRetrieveAll() throws SQLException {
        List<MaterialeDidattico> lista = new ArrayList<>();
        String sql = "SELECT IDMateriale, Titolo, PercorsoFile, Formato, DataCaricamento, IDTutor, IDRichiedente " +
                "FROM Materiale_Didattico ORDER BY DataCaricamento DESC";
        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            con = ConnectionPool.getConnection();
            ps = con.prepareStatement(sql);
            rs = ps.executeQuery();

            while (rs.next()) {
                lista.add(extractFromResultSet(rs));
            }
            return lista;
        } finally {
            if (rs != null) rs.close();
            if (ps != null) ps.close();
            ConnectionPool.releaseConnection(con);
        }
    }

    /**
     * Consultazione lato Tutor: restituisce tutti i materiali caricati dal Tutor,
     * opzionalmente filtrati per un singolo Richiedente destinatario.
     */
    public List doRetrieveByTutor(int idTutor, Integer idRichiedenteFiltro) throws SQLException {
        List <Map<String, Object>> lista= new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT m.IDMateriale, m.Titolo, m.PercorsoFile, m.Formato, m.DataCaricamento, " +
                        "m.IDRichiedente, u.Nome AS NomeRichiedente, u.Cognome AS CognomeRichiedente " +
                        "FROM Materiale_Didattico m " +
                        "JOIN Utente u ON m.IDRichiedente = u.IDUtente " +
                        "WHERE m.IDTutor = ? "
        );
        if (idRichiedenteFiltro != null && idRichiedenteFiltro > 0) {
            sql.append("AND m.IDRichiedente = ? ");
        }
        sql.append("ORDER BY m.DataCaricamento DESC");

        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            con = ConnectionPool.getConnection();
            ps = con.prepareStatement(sql.toString());
            ps.setInt(1, idTutor);
            if (idRichiedenteFiltro != null && idRichiedenteFiltro > 0) {
                ps.setInt(2, idRichiedenteFiltro);
            }
            rs = ps.executeQuery();

            while (rs.next()) {
                Map<String, Object> row = new HashMap<>();
                row.put("idMateriale", rs.getInt("IDMateriale"));
                row.put("titolo", rs.getString("Titolo"));
                row.put("percorsoFile", rs.getString("PercorsoFile"));
                row.put("formato", rs.getString("Formato"));
                row.put("dataCaricamento", rs.getTimestamp("DataCaricamento"));
                row.put("idRichiedente", rs.getInt("IDRichiedente"));
                row.put("nomeRichiedente", rs.getString("NomeRichiedente"));
                row.put("cognomeRichiedente", rs.getString("CognomeRichiedente"));
                lista.add(row);
            }
            return lista;
        } finally {
            if (rs != null) rs.close();
            if (ps != null) ps.close();
            ConnectionPool.releaseConnection(con);
        }
    }

    /**
     * Consultazione lato Richiedente: restituisce esclusivamente i materiali destinati
     * a questo singolo Richiedente.
     */
    public List doRetrieveByRichiedente(int idRichiedente) throws SQLException {
        List lista = new ArrayList<>();
        String sql = "SELECT m.IDMateriale, m.Titolo, m.PercorsoFile, m.Formato, m.DataCaricamento, " +
                "m.IDTutor, u.Nome AS NomeTutor, u.Cognome AS CognomeTutor " +
                "FROM Materiale_Didattico m " +
                "JOIN Utente u ON m.IDTutor = u.IDUtente " +
                "WHERE m.IDRichiedente = ? " +
                "ORDER BY m.DataCaricamento DESC";

        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            con = ConnectionPool.getConnection();
            ps = con.prepareStatement(sql);
            ps.setInt(1, idRichiedente);
            rs = ps.executeQuery();

            while (rs.next()) {
                Map<String, Object> row = new HashMap<>();
                row.put("idMateriale", rs.getInt("IDMateriale"));
                row.put("titolo", rs.getString("Titolo"));
                row.put("percorsoFile", rs.getString("PercorsoFile"));
                row.put("formato", rs.getString("Formato"));
                row.put("dataCaricamento", rs.getTimestamp("DataCaricamento"));
                row.put("idTutor", rs.getInt("IDTutor"));
                row.put("nomeTutor", rs.getString("NomeTutor"));
                row.put("cognomeTutor", rs.getString("CognomeTutor"));
                lista.add(row);
            }
            return lista;
        } finally {
            if (rs != null) rs.close();
            if (ps != null) ps.close();
            ConnectionPool.releaseConnection(con);
        }
    }

    /**
     * Aggiorna il titolo di un materiale didattico appartenente al Tutor.
     */
    public boolean doUpdate(MaterialeDidattico mat) throws SQLException {
        String sql = "UPDATE Materiale_Didattico SET Titolo = ? WHERE IDMateriale = ? AND IDTutor = ?";
        Connection con = null;
        PreparedStatement ps = null;

        try {
            con = ConnectionPool.getConnection();
            ps = con.prepareStatement(sql);
            ps.setString(1, mat.getTitolo());
            ps.setInt(2, mat.getIdMateriale());
            ps.setInt(3, mat.getIdTutor());
            return ps.executeUpdate() > 0;
        } finally {
            if (ps != null) ps.close();
            ConnectionPool.releaseConnection(con);
        }
    }

    /**
     * Elimina un materiale didattico verificando che appartenga al Tutor richiedente.
     */
    public boolean doDelete(int idMateriale, int idTutor) throws SQLException {
        String sql = "DELETE FROM Materiale_Didattico WHERE IDMateriale = ? AND IDTutor = ?";
        Connection con = null;
        PreparedStatement ps = null;

        try {
            con = ConnectionPool.getConnection();
            ps = con.prepareStatement(sql);
            ps.setInt(1, idMateriale);
            ps.setInt(2, idTutor);
            return ps.executeUpdate() > 0;
        } finally {
            if (ps != null) ps.close();
            ConnectionPool.releaseConnection(con);
        }
    }

    private MaterialeDidattico extractFromResultSet(ResultSet rs) throws SQLException {
        return new MaterialeDidattico(
                rs.getInt("IDMateriale"),
                rs.getString("Titolo"),
                rs.getString("PercorsoFile"),
                rs.getString("Formato"),
                rs.getTimestamp("DataCaricamento"),
                rs.getInt("IDTutor"),
                rs.getInt("IDRichiedente")
        );
    }
}