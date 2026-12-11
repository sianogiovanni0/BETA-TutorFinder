package it.unisa.tutorfinder.model.dao;

import it.unisa.tutorfinder.model.bean.Materia;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MateriaDAO {

    /**
     * Restituisce tutte le materie (opzionalmente filtrate per Corso di Laurea).
     */
    public List<Materia> doRetrieveAll() throws SQLException {
        List<Materia> materie = new ArrayList<>();
        String sql = "SELECT IDMateria, NomeMateria, CorsoDiLaurea FROM Materia ORDER BY NomeMateria ASC";

        try (Connection con = ConnectionPool.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                materie.add(new Materia(
                        rs.getInt("IDMateria"),
                        rs.getString("NomeMateria"),
                        rs.getString("CorsoDiLaurea")
                ));
            }
        }
        return materie;
    }

    /**
     * Restituisce i nomi delle materie insegnate da uno specifico Tutor.
     */
    public List<String> getMaterieByTutor(int idTutor) throws SQLException {
        List<String> nomiMaterie = new ArrayList<>();
        String sql = "SELECT m.NomeMateria " +
                "FROM Materia m " +
                "JOIN Insegnare i ON m.IDMateria = i.IDMateria " +
                "WHERE i.IDTutor = ? " +
                "ORDER BY m.NomeMateria ASC";

        try (Connection con = ConnectionPool.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idTutor);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    nomiMaterie.add(rs.getString("NomeMateria"));
                }
            }
        }
        return nomiMaterie;
    }
}