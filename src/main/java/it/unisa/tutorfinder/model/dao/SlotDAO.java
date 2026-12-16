package it.unisa.tutorfinder.model.dao;

import it.unisa.tutorfinder.model.bean.SlotDisponibilita;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class SlotDAO {

    /**
     * Inserisce un nuovo slot di disponibilità per un Tutor.
     */
    public boolean doSave(SlotDisponibilita slot) throws SQLException {
        String sql = "INSERT INTO Slot_Disponibilita (Data, OraInizio, OraFine, StatoSlot, IDTutor) " +
                "VALUES (?, ?, ?, 'Disponibile', ?)";
        Connection con = null;
        PreparedStatement ps = null;
        ResultSet keys = null;

        try {
            con = ConnectionPool.getConnection();
            ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setDate(1, slot.getData());
            ps.setTime(2, slot.getOraInizio());
            ps.setTime(3, slot.getOraFine());
            ps.setInt(4, slot.getIdTutor());

            if (ps.executeUpdate() > 0) {
                keys = ps.getGeneratedKeys();
                if (keys.next()) {
                    slot.setIdSlot(keys.getInt(1));
                }
                return true;
            }
            return false;
        } finally {
            if (keys != null) keys.close();
            if (ps != null) ps.close();
            ConnectionPool.releaseConnection(con);
        }
    }

    /**
     * Recupera uno slot tramite IDSlot.
     */
    public SlotDisponibilita doRetrieveByKey(int idSlot) throws SQLException {
        String sql = "SELECT IDSlot, Data, OraInizio, OraFine, StatoSlot, IDTutor " +
                "FROM Slot_Disponibilita WHERE IDSlot = ?";
        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            con = ConnectionPool.getConnection();
            ps = con.prepareStatement(sql);
            ps.setInt(1, idSlot);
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
     * Recupera gli slot DISPONIBILI e futuri di un Tutor (per la prenotazione lato Richiedente).
     */
    public List<SlotDisponibilita> doRetrieveDisponibiliByTutor(int idTutor) throws SQLException {
        List<SlotDisponibilita> slots = new ArrayList<>();
        String sql = "SELECT IDSlot, Data, OraInizio, OraFine, StatoSlot, IDTutor " +
                "FROM Slot_Disponibilita " +
                "WHERE IDTutor = ? AND StatoSlot = 'Disponibile' " +
                "AND (Data > CURDATE() OR (Data = CURDATE() AND OraInizio > CURTIME())) " +
                "ORDER BY Data ASC, OraInizio ASC";

        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            con = ConnectionPool.getConnection();
            ps = con.prepareStatement(sql);
            ps.setInt(1, idTutor);
            rs = ps.executeQuery();

            while (rs.next()) {
                slots.add(extractFromResultSet(rs));
            }
            return slots;
        } finally {
            if (rs != null) rs.close();
            if (ps != null) ps.close();
            ConnectionPool.releaseConnection(con);
        }
    }

    /**
     * Recupera tutti gli slot di un Tutor (per la dashboard calendario lato Tutor).
     */
    public List<SlotDisponibilita> doRetrieveAllByTutor(int idTutor) throws SQLException {
        List<SlotDisponibilita> slots = new ArrayList<>();
        String sql = "SELECT IDSlot, Data, OraInizio, OraFine, StatoSlot, IDTutor " +
                "FROM Slot_Disponibilita WHERE IDTutor = ? " +
                "ORDER BY Data DESC, OraInizio ASC";

        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            con = ConnectionPool.getConnection();
            ps = con.prepareStatement(sql);
            ps.setInt(1, idTutor);
            rs = ps.executeQuery();

            while (rs.next()) {
                slots.add(extractFromResultSet(rs));
            }
            return slots;
        } finally {
            if (rs != null) rs.close();
            if (ps != null) ps.close();
            ConnectionPool.releaseConnection(con);
        }
    }

    /**
     * Elimina uno slot solo se appartiene al Tutor ed è ancora 'Disponibile' (non prenotato).
     */
    public boolean doDelete(int idSlot, int idTutor) throws SQLException {
        String sql = "DELETE FROM Slot_Disponibilita " +
                "WHERE IDSlot = ? AND IDTutor = ? AND StatoSlot = 'Disponibile'";
        Connection con = null;
        PreparedStatement ps = null;

        try {
            con = ConnectionPool.getConnection();
            ps = con.prepareStatement(sql);
            ps.setInt(1, idSlot);
            ps.setInt(2, idTutor);
            return ps.executeUpdate() > 0;
        } finally {
            if (ps != null) ps.close();
            ConnectionPool.releaseConnection(con);
        }
    }

    private SlotDisponibilita extractFromResultSet(ResultSet rs) throws SQLException {
        return new SlotDisponibilita(
                rs.getInt("IDSlot"),
                rs.getDate("Data"),
                rs.getTime("OraInizio"),
                rs.getTime("OraFine"),
                rs.getString("StatoSlot"),
                rs.getInt("IDTutor")
        );
    }
}