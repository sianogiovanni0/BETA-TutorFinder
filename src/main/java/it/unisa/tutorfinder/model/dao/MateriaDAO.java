package it.unisa.tutorfinder.model.dao;

import it.unisa.tutorfinder.model.bean.Materia;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MateriaDAO {

    /**
     * Restituisce tutte le materie presenti a catalogo.
     */
    public List<Materia> doRetrieveAll() throws SQLException {
        List<Materia> materie = new ArrayList<>();
        String sql = "SELECT IDMateria, NomeMateria, CorsoDiLaurea FROM Materia ORDER BY NomeMateria ASC";

        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            con = ConnectionPool.getConnection();
            ps = con.prepareStatement(sql);
            rs = ps.executeQuery();

            while (rs.next()) {
                materie.add(new Materia(
                        rs.getInt("IDMateria"),
                        rs.getString("NomeMateria"),
                        rs.getString("CorsoDiLaurea")
                ));
            }
            return materie;
        } finally {
            if (rs != null) rs.close();
            if (ps != null) ps.close();
            ConnectionPool.releaseConnection(con);
        }
    }

    /**
     * Restituisce gli oggetti Materia completi insegnati da uno specifico Tutor
     * (usato in ProfiloTutorServlet e nella dashboard Tutor).
     */
    public List<Materia> doRetrieveByTutor(int idTutor) throws SQLException {
        List<Materia> materie = new ArrayList<>();
        String sql = "SELECT m.IDMateria, m.NomeMateria, m.CorsoDiLaurea " +
                "FROM Materia m " +
                "JOIN Insegnare i ON m.IDMateria = i.IDMateria " +
                "WHERE i.IDTutor = ? " +
                "ORDER BY m.NomeMateria ASC";

        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            con = ConnectionPool.getConnection();
            ps = con.prepareStatement(sql);
            ps.setInt(1, idTutor);
            rs = ps.executeQuery();

            while (rs.next()) {
                materie.add(new Materia(
                        rs.getInt("IDMateria"),
                        rs.getString("NomeMateria"),
                        rs.getString("CorsoDiLaurea")
                ));
            }
            return materie;
        } finally {
            if (rs != null) rs.close();
            if (ps != null) ps.close();
            ConnectionPool.releaseConnection(con);
        }
    }

    /**
     * Restituisce solo i nomi delle materie insegnate da uno specifico Tutor
     * (mantenuto per retrocompatibilità con TutorDAO).
     */
    public List<String> getMaterieByTutor(int idTutor) throws SQLException {
        List<String> nomiMaterie = new ArrayList<>();
        for (Materia m : doRetrieveByTutor(idTutor)) {
            nomiMaterie.add(m.getNomeMateria());
        }
        return nomiMaterie;
    }

    /**
     * Associa una materia a un Tutor nella tabella Insegnare (lato Dashboard Tutor).
     */
    public boolean assegnaMateriaTutor(int idTutor, int idMateria) throws SQLException {
        String sql = "INSERT IGNORE INTO Insegnare (IDTutor, IDMateria) VALUES (?, ?)";
        Connection con = null;
        PreparedStatement ps = null;

        try {
            con = ConnectionPool.getConnection();
            ps = con.prepareStatement(sql);
            ps.setInt(1, idTutor);
            ps.setInt(2, idMateria);
            return ps.executeUpdate() > 0;
        } finally {
            if (ps != null) ps.close();
            ConnectionPool.releaseConnection(con);
        }
    }

    /**
     * Rimuove l'associazione tra un Tutor e una materia nella tabella Insegnare.
     */
    public boolean rimuoviMateriaTutor(int idTutor, int idMateria) throws SQLException {
        String sql = "DELETE FROM Insegnare WHERE IDTutor = ? AND IDMateria = ?";
        Connection con = null;
        PreparedStatement ps = null;

        try {
            con = ConnectionPool.getConnection();
            ps = con.prepareStatement(sql);
            ps.setInt(1, idTutor);
            ps.setInt(2, idMateria);
            return ps.executeUpdate() > 0;
        } finally {
            if (ps != null) ps.close();
            ConnectionPool.releaseConnection(con);
        }
    }
}