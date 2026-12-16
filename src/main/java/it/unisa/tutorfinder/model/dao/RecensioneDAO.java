package it.unisa.tutorfinder.model.dao;

import it.unisa.tutorfinder.model.bean.Recensione;
import it.unisa.tutorfinder.model.dao.ConnectionPool;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RecensioneDAO {

    /**
     * Recupera i dettagli di una prenotazione verificando che appartenga al richiedente,
     * sia nello stato 'Completata' e non sia già stata recensita.
     */
    public Map<String, Object> getDettagliPrenotazioneValutabile(int idPrenotazione, int idRichiedente) throws SQLException {
        String sql = "SELECT p.IDPrenotazione, p.IDTutor, p.Stato, m.NomeMateria, " +
                "u.Nome AS NomeTutor, u.Cognome AS CognomeTutor, " +
                "s.DataLezione, s.OraInizio, s.OraFine, " +
                "(SELECT COUNT(*) FROM Recensione r WHERE r.IDPrenotazione = p.IDPrenotazione) AS GiaRecensita " +
                "FROM Prenotazione p " +
                "JOIN Materia m ON p.IDMateria = m.IDMateria " +
                "JOIN Utente u ON p.IDTutor = u.IDUtente " +
                "JOIN SlotDisponibilita s ON p.IDSlot = s.IDSlot " +
                "WHERE p.IDPrenotazione = ? AND p.IDRichiedente = ?";

        try (Connection con = ConnectionPool.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idPrenotazione);
            ps.setInt(2, idRichiedente);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Map<String, Object> dati = new HashMap<>();
                    dati.put("idPrenotazione", rs.getInt("IDPrenotazione"));
                    dati.put("idTutor", rs.getInt("IDTutor"));
                    dati.put("stato", rs.getString("Stato"));
                    dati.put("nomeMateria", rs.getString("NomeMateria"));
                    dati.put("nomeTutor", rs.getString("NomeTutor"));
                    dati.put("cognomeTutor", rs.getString("CognomeTutor"));
                    dati.put("dataLezione", rs.getDate("DataLezione"));
                    dati.put("oraInizio", rs.getTime("OraInizio"));
                    dati.put("oraFine", rs.getTime("OraFine"));
                    dati.put("giaRecensita", rs.getInt("GiaRecensita") > 0);
                    return dati;
                }
            }
        }
        return null;
    }

    /**
     * Inserisce una nuova recensione e ricalcola automaticamente la MediaValutazione
     * del Tutor in un'unica transazione atomica.
     */
    public boolean doSaveAndUpdateMedia(Recensione r) throws SQLException {
        String sqlInsert = "INSERT INTO Recensione (IDPrenotazione, IDRichiedente, IDTutor, Valutazione, Commento, DataRecensione) " +
                "VALUES (?, ?, ?, ?, ?, NOW())";
        String sqlAvg = "SELECT COALESCE(ROUND(AVG(Valutazione), 2), 0.00) AS NuovaMedia " +
                "FROM Recensione WHERE IDTutor = ?";
        String sqlUpdateTutor = "UPDATE Tutor SET MediaValutazione = ? WHERE IDUtente = ?";

        Connection con = null;
        PreparedStatement psInsert = null;
        PreparedStatement psAvg = null;
        PreparedStatement psUpdate = null;

        try {
            con = ConnectionPool.getConnection();
            con.setAutoCommit(false);

            psInsert = con.prepareStatement(sqlInsert);
            psInsert.setInt(1, r.getIdPrenotazione());
            psInsert.setInt(2, r.getIdRichiedente());
            psInsert.setInt(3, r.getIdTutor());
            psInsert.setInt(4, r.getValutazione());
            if (r.getCommento() != null && !r.getCommento().trim().isEmpty()) {
                psInsert.setString(5, r.getCommento().trim());
            } else {
                psInsert.setNull(5, Types.VARCHAR);
            }

            if (psInsert.executeUpdate() == 0) {
                con.rollback();
                return false;
            }

            double nuovaMedia = 0.0;
            psAvg = con.prepareStatement(sqlAvg);
            psAvg.setInt(1, r.getIdTutor());
            try (ResultSet rs = psAvg.executeQuery()) {
                if (rs.next()) {
                    nuovaMedia = rs.getDouble("NuovaMedia");
                }
            }

            psUpdate = con.prepareStatement(sqlUpdateTutor);
            psUpdate.setDouble(1, nuovaMedia);
            psUpdate.setInt(2, r.getIdTutor());
            psUpdate.executeUpdate();

            con.commit();
            return true;
        } catch (SQLException e) {
            if (con != null) con.rollback();
            throw e;
        } finally {
            if (psUpdate != null) psUpdate.close();
            if (psAvg != null) psAvg.close();
            if (psInsert != null) psInsert.close();
            if (con != null) {
                con.setAutoCommit(true);
                ConnectionPool.releaseConnection(con);
            }
        }
    }

    /**
     * Recupera tutte le recensioni ricevute da un Tutor, ordinate dalla più recente.
     */
    public List> doRetrieveByTutor(int idTutor) throws SQLException {
        String sql = "SELECT r.IDRecensione, r.Valutazione, r.Commento, r.DataRecensione, " +
                "u.Nome AS NomeRichiedente, u.Cognome AS CognomeRichiedente, " +
                "m.NomeMateria " +
                "FROM Recensione r " +
                "JOIN Utente u ON r.IDRichiedente = u.IDUtente " +
                "JOIN Prenotazione p ON r.IDPrenotazione = p.IDPrenotazione " +
                "JOIN Materia m ON p.IDMateria = m.IDMateria " +
                "WHERE r.IDTutor = ? " +
                "ORDER BY r.DataRecensione DESC";

        List> lista = new ArrayList<>();

        try (Connection con = ConnectionPool.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idTutor);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> item = new HashMap<>();
                    item.put("idRecensione", rs.getInt("IDRecensione"));
                    item.put("valutazione", rs.getInt("Valutazione"));
                    item.put("commento", rs.getString("Commento"));
                    item.put("dataRecensione", rs.getTimestamp("DataRecensione"));
                    item.put("nomeRichiedente", rs.getString("NomeRichiedente"));
                    item.put("cognomeRichiedente", rs.getString("CognomeRichiedente"));
                    item.put("nomeMateria", rs.getString("NomeMateria"));
                    lista.add(item);
                }
            }
        }
        return lista;
    }
}