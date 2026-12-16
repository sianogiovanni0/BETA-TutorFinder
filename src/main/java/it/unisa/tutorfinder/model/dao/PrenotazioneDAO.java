package it.unisa.tutorfinder.model.dao;

import it.unisa.tutorfinder.model.bean.Prenotazione;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Time;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PrenotazioneDAO {

    /**
     * Servizio: InserisciRichiestaPrenotazione
     * Inserisce una nuova prenotazione in stato 'In Attesa' e imposta lo slot su 'Occupato'.
     */
    public boolean doSave(Prenotazione p) throws SQLException {
        String checkSlotSql = "SELECT StatoSlot FROM Slot_Disponibilita WHERE IDSlot = ? FOR UPDATE";
        String insertPrenSql = "INSERT INTO Prenotazione " +
                "(DataPrenotazione, ModalitaScelta, Tariffa, Stato, IDRichiedente, IDSlot, IDMateria) " +
                "VALUES (CURRENT_TIMESTAMP, ?, ?, ?, ?, ?, ?)";
        String updateSlotSql = "UPDATE Slot_Disponibilita SET StatoSlot = 'Occupato' WHERE IDSlot = ?";

        Connection con = null;
        try {
            con = ConnectionPool.getConnection();
            con.setAutoCommit(false);

            try (PreparedStatement psCheck = con.prepareStatement(checkSlotSql)) {
                psCheck.setInt(1, p.getIdSlot());
                try (ResultSet rs = psCheck.executeQuery()) {
                    if (!rs.next() || !"Disponibile".equals(rs.getString("StatoSlot"))) {
                        con.rollback();
                        return false;
                    }
                }
            }

            String statoIniziale = (p.getStato() != null && !p.getStato().isEmpty()) ? p.getStato() : "In Attesa";

            try (PreparedStatement psInsert = con.prepareStatement(insertPrenSql, Statement.RETURN_GENERATED_KEYS)) {
                psInsert.setString(1, p.getModalitaScelta());
                psInsert.setBigDecimal(2, p.getTariffa());
                psInsert.setString(3, statoIniziale);
                psInsert.setInt(4, p.getIdRichiedente());
                psInsert.setInt(5, p.getIdSlot());
                psInsert.setInt(6, p.getIdMateria());

                if (psInsert.executeUpdate() == 0) {
                    con.rollback();
                    return false;
                }

                try (ResultSet keys = psInsert.getGeneratedKeys()) {
                    if (keys.next()) {
                        p.setIdPrenotazione(keys.getInt(1));
                    }
                }
            }

            try (PreparedStatement psUpdateSlot = con.prepareStatement(updateSlotSql)) {
                psUpdateSlot.setInt(1, p.getIdSlot());
                psUpdateSlot.executeUpdate();
            }

            con.commit();
            return true;

        } catch (SQLException e) {
            if (con != null) {
                try {
                    con.rollback();
                } catch (SQLException ex) {
                    e.addSuppressed(ex);
                }
            }
            throw e;
        } finally {
            if (con != null) {
                try {
                    con.setAutoCommit(true);
                } finally {
                    ConnectionPool.releaseConnection(con);
                }
            }
        }
    }

    public Prenotazione doRetrieveByKey(int idPrenotazione) throws SQLException {
        String sql = "SELECT IDPrenotazione, DataPrenotazione, ModalitaScelta, Tariffa, Stato, " +
                "IDRichiedente, IDSlot, IDMateria FROM Prenotazione WHERE IDPrenotazione = ?";
        Connection con = null;

        try {
            con = ConnectionPool.getConnection();
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, idPrenotazione);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return extractFromResultSet(rs);
                    }
                    return null;
                }
            }
        } finally {
            if (con != null) {
                ConnectionPool.releaseConnection(con);
            }
        }
    }

    public List<Prenotazione> doRetrieveAll() throws SQLException {
        List<Prenotazione> lista = new ArrayList<>();
        String sql = "SELECT IDPrenotazione, DataPrenotazione, ModalitaScelta, Tariffa, Stato, " +
                "IDRichiedente, IDSlot, IDMateria FROM Prenotazione ORDER BY DataPrenotazione DESC";
        Connection con = null;

        try {
            con = ConnectionPool.getConnection();
            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(extractFromResultSet(rs));
                }
            }
            return lista;
        } finally {
            if (con != null) {
                ConnectionPool.releaseConnection(con);
            }
        }
    }

    public List<Map<String, Object>> doRetrieveByRichiedente(int idRichiedente) throws SQLException {
        List<Map<String, Object>> lista = new ArrayList<>();
        String sql = "SELECT p.IDPrenotazione, p.DataPrenotazione, p.ModalitaScelta, p.Tariffa, p.Stato, " +
                "s.IDSlot, s.Data AS DataLezione, s.OraInizio, s.OraFine, " +
                "m.IDMateria, m.NomeMateria, " +
                "u.IDUtente AS IDTutor, u.Nome AS NomeTutor, u.Cognome AS CognomeTutor, " +
                "(SELECT COUNT(*) FROM Recensione rec WHERE rec.IDPrenotazione = p.IDPrenotazione) AS GiaRecensita " +
                "FROM Prenotazione p " +
                "JOIN Slot_Disponibilita s ON p.IDSlot = s.IDSlot " +
                "JOIN Materia m ON p.IDMateria = m.IDMateria " +
                "JOIN Utente u ON s.IDTutor = u.IDUtente " +
                "WHERE p.IDRichiedente = ? " +
                "ORDER BY s.Data DESC, s.OraInizio DESC";

        Connection con = null;

        try {
            con = ConnectionPool.getConnection();
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, idRichiedente);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Date dataLezione = rs.getDate("DataLezione");
                        Time inizio = rs.getTime("OraInizio");
                        Time fine = rs.getTime("OraFine");
                        double ore = calcolaOre(inizio, fine);

                        // Verifica se mancano almeno 24 ore all'inizio della lezione (per abilitare il tasto Annulla nella UI)
                        LocalDateTime inizioLezione = LocalDateTime.of(dataLezione.toLocalDate(), inizio.toLocalTime());
                        boolean annullabile24h = ("In Attesa".equals(rs.getString("Stato")) || "Confermata".equals(rs.getString("Stato")))
                                && Duration.between(LocalDateTime.now(), inizioLezione).toHours() >= 24;

                        Map<String, Object> row = new HashMap<>();
                        row.put("idPrenotazione", rs.getInt("IDPrenotazione"));
                        row.put("dataPrenotazione", rs.getTimestamp("DataPrenotazione"));
                        row.put("modalitaScelta", rs.getString("ModalitaScelta"));
                        row.put("tariffa", rs.getBigDecimal("Tariffa"));
                        row.put("stato", rs.getString("Stato"));
                        row.put("idSlot", rs.getInt("IDSlot"));
                        row.put("dataLezione", dataLezione);
                        row.put("oraInizio", inizio);
                        row.put("oraFine", fine);
                        row.put("oreLezione", ore);
                        row.put("idMateria", rs.getInt("IDMateria"));
                        row.put("nomeMateria", rs.getString("NomeMateria"));
                        row.put("idTutor", rs.getInt("IDTutor"));
                        row.put("nomeTutor", rs.getString("NomeTutor"));
                        row.put("cognomeTutor", rs.getString("CognomeTutor"));
                        row.put("giaRecensita", rs.getInt("GiaRecensita") > 0);
                        row.put("annullabile24h", annullabile24h);
                        lista.add(row);
                    }
                }
            }
            return lista;
        } finally {
            if (con != null) {
                ConnectionPool.releaseConnection(con);
            }
        }
    }

    public List<Map<String, Object>> doRetrieveByTutor(int idTutor) throws SQLException {
        List<Map<String, Object>> lista = new ArrayList<>();
        String sql = "SELECT p.IDPrenotazione, p.DataPrenotazione, p.ModalitaScelta, p.Tariffa, p.Stato, " +
                "s.IDSlot, s.Data AS DataLezione, s.OraInizio, s.OraFine, " +
                "m.NomeMateria, " +
                "u.IDUtente AS IDRichiedente, u.Nome AS NomeRichiedente, u.Cognome AS CognomeRichiedente, " +
                "u.Email AS EmailRichiedente, u.DataDiNascita AS DataDiNascitaRichiedente, u.Bio AS BioRichiedente, " +
                "r.CorsoDiLaurea AS CorsoDiLaureaRichiedente, r.AnnoIscrizione AS AnnoIscrizioneRichiedente " +
                "FROM Prenotazione p " +
                "JOIN Slot_Disponibilita s ON p.IDSlot = s.IDSlot " +
                "JOIN Materia m ON p.IDMateria = m.IDMateria " +
                "JOIN Utente u ON p.IDRichiedente = u.IDUtente " +
                "JOIN Richiedente r ON u.IDUtente = r.IDUtente " +
                "WHERE s.IDTutor = ? " +
                "ORDER BY CASE p.Stato " +
                "WHEN 'In Attesa' THEN 1 " +
                "WHEN 'Confermata' THEN 2 " +
                "WHEN 'Completata' THEN 3 " +
                "WHEN 'Annullata' THEN 4 " +
                "ELSE 5 END, s.Data DESC, s.OraInizio DESC";

        Connection con = null;

        try {
            con = ConnectionPool.getConnection();
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, idTutor);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Time inizio = rs.getTime("OraInizio");
                        Time fine = rs.getTime("OraFine");
                        double ore = calcolaOre(inizio, fine);

                        Map<String, Object> row = new HashMap<>();
                        row.put("idPrenotazione", rs.getInt("IDPrenotazione"));
                        row.put("dataPrenotazione", rs.getTimestamp("DataPrenotazione"));
                        row.put("modalitaScelta", rs.getString("ModalitaScelta"));
                        row.put("tariffa", rs.getBigDecimal("Tariffa"));
                        row.put("stato", rs.getString("Stato"));
                        row.put("idSlot", rs.getInt("IDSlot"));
                        row.put("dataLezione", rs.getDate("DataLezione"));
                        row.put("oraInizio", inizio);
                        row.put("oraFine", fine);
                        row.put("oreLezione", ore);
                        row.put("nomeMateria", rs.getString("NomeMateria"));
                        row.put("idRichiedente", rs.getInt("IDRichiedente"));
                        row.put("nomeRichiedente", rs.getString("NomeRichiedente"));
                        row.put("cognomeRichiedente", rs.getString("CognomeRichiedente"));
                        row.put("emailRichiedente", rs.getString("EmailRichiedente"));
                        row.put("dataDiNascitaRichiedente", rs.getDate("DataDiNascitaRichiedente"));
                        row.put("bioRichiedente", rs.getString("BioRichiedente"));
                        row.put("corsoDiLaureaRichiedente", rs.getString("CorsoDiLaureaRichiedente"));
                        row.put("annoIscrizioneRichiedente", rs.getInt("AnnoIscrizioneRichiedente"));
                        lista.add(row);
                    }
                }
            }
            return lista;
        } finally {
            if (con != null) {
                ConnectionPool.releaseConnection(con);
            }
        }
    }

    public List<Map<String, Object>> doRetrieveStudentiByTutor(int idTutor) throws SQLException {
        List<Map<String, Object>> studenti = new ArrayList<>();
        String sql = "SELECT DISTINCT u.IDUtente, u.Nome, u.Cognome, u.Email, r.CorsoDiLaurea, r.AnnoIscrizione " +
                "FROM Prenotazione p " +
                "JOIN Slot_Disponibilita s ON p.IDSlot = s.IDSlot " +
                "JOIN Utente u ON p.IDRichiedente = u.IDUtente " +
                "JOIN Richiedente r ON u.IDUtente = r.IDUtente " +
                "WHERE s.IDTutor = ? AND p.Stato IN ('In Attesa', 'Confermata', 'Completata') " +
                "ORDER BY u.Cognome ASC, u.Nome ASC";

        Connection con = null;

        try {
            con = ConnectionPool.getConnection();
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, idTutor);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Map<String, Object> s = new HashMap<>();
                        s.put("idRichiedente", rs.getInt("IDUtente"));
                        s.put("nome", rs.getString("Nome"));
                        s.put("cognome", rs.getString("Cognome"));
                        s.put("email", rs.getString("Email"));
                        s.put("corsoDiLaurea", rs.getString("CorsoDiLaurea"));
                        s.put("annoIscrizione", rs.getInt("AnnoIscrizione"));
                        studenti.add(s);
                    }
                }
            }
            return studenti;
        } finally {
            if (con != null) {
                ConnectionPool.releaseConnection(con);
            }
        }
    }

    /**
     * Servizio: AggiornaStatoPrenotazione (lato Tutor)
     */
    public boolean aggiornaStatoPrenotazione(int idPrenotazione, int idTutor, String nuovoStato) throws SQLException {
        String selectSql = "SELECT p.IDSlot, p.Stato FROM Prenotazione p " +
                "JOIN Slot_Disponibilita s ON p.IDSlot = s.IDSlot " +
                "WHERE p.IDPrenotazione = ? AND s.IDTutor = ? FOR UPDATE";
        String updatePrenSql = "UPDATE Prenotazione SET Stato = ? WHERE IDPrenotazione = ?";
        String updateSlotSql = "UPDATE Slot_Disponibilita SET StatoSlot = ? WHERE IDSlot = ?";

        Connection con = null;

        try {
            con = ConnectionPool.getConnection();
            con.setAutoCommit(false);

            int idSlot;
            String statoAttuale;

            try (PreparedStatement psSel = con.prepareStatement(selectSql)) {
                psSel.setInt(1, idPrenotazione);
                psSel.setInt(2, idTutor);
                try (ResultSet rs = psSel.executeQuery()) {
                    if (!rs.next()) {
                        con.rollback();
                        return false;
                    }
                    idSlot = rs.getInt("IDSlot");
                    statoAttuale = rs.getString("Stato");
                }
            }

            boolean transizioneValida =
                    ("In Attesa".equals(statoAttuale) && ("Confermata".equals(nuovoStato) || "Annullata".equals(nuovoStato))) ||
                            ("Confermata".equals(statoAttuale) && ("Completata".equals(nuovoStato) || "Annullata".equals(nuovoStato)));

            if (!transizioneValida) {
                con.rollback();
                return false;
            }

            try (PreparedStatement psPren = con.prepareStatement(updatePrenSql)) {
                psPren.setString(1, nuovoStato);
                psPren.setInt(2, idPrenotazione);
                psPren.executeUpdate();
            }

            String statoSlot = "Annullata".equals(nuovoStato) ? "Disponibile" : "Occupato";
            try (PreparedStatement psSlot = con.prepareStatement(updateSlotSql)) {
                psSlot.setString(1, statoSlot);
                psSlot.setInt(2, idSlot);
                psSlot.executeUpdate();
            }

            con.commit();
            return true;

        } catch (SQLException e) {
            if (con != null) {
                try {
                    con.rollback();
                } catch (SQLException ex) {
                    e.addSuppressed(ex);
                }
            }
            throw e;
        } finally {
            if (con != null) {
                try {
                    con.setAutoCommit(true);
                } finally {
                    ConnectionPool.releaseConnection(con);
                }
            }
        }
    }

    /**
     * Servizio: AnnullaPrenotazione24h (lato Richiedente)
     * Consente l'annullamento solo se mancano almeno 24 ore all'inizio della lezione e libera lo slot.
     */
    public boolean annullaPrenotazione24h(int idPrenotazione, int idRichiedente) throws SQLException {
        String selectSql = "SELECT p.IDSlot, p.Stato, s.Data, s.OraInizio " +
                "FROM Prenotazione p " +
                "JOIN Slot_Disponibilita s ON p.IDSlot = s.IDSlot " +
                "WHERE p.IDPrenotazione = ? AND p.IDRichiedente = ? FOR UPDATE";
        String updatePrenSql = "UPDATE Prenotazione SET Stato = 'Annullata' WHERE IDPrenotazione = ?";
        String updateSlotSql = "UPDATE Slot_Disponibilita SET StatoSlot = 'Disponibile' WHERE IDSlot = ?";

        Connection con = null;
        try {
            con = ConnectionPool.getConnection();
            con.setAutoCommit(false);

            int idSlot;
            try (PreparedStatement psSel = con.prepareStatement(selectSql)) {
                psSel.setInt(1, idPrenotazione);
                psSel.setInt(2, idRichiedente);
                try (ResultSet rs = psSel.executeQuery()) {
                    if (!rs.next()) {
                        con.rollback();
                        return false;
                    }
                    String stato = rs.getString("Stato");
                    if (!"In Attesa".equals(stato) && !"Confermata".equals(stato)) {
                        con.rollback();
                        return false;
                    }
                    LocalDateTime inizioLezione = LocalDateTime.of(
                            rs.getDate("Data").toLocalDate(),
                            rs.getTime("OraInizio").toLocalTime()
                    );
                    if (Duration.between(LocalDateTime.now(), inizioLezione).toHours() < 24) {
                        con.rollback();
                        return false;
                    }
                    idSlot = rs.getInt("IDSlot");
                }
            }

            try (PreparedStatement psPren = con.prepareStatement(updatePrenSql)) {
                psPren.setInt(1, idPrenotazione);
                psPren.executeUpdate();
            }

            try (PreparedStatement psSlot = con.prepareStatement(updateSlotSql)) {
                psSlot.setInt(1, idSlot);
                psSlot.executeUpdate();
            }

            con.commit();
            return true;
        } catch (SQLException e) {
            if (con != null) con.rollback();
            throw e;
        } finally {
            if (con != null) {
                con.setAutoCommit(true);
                ConnectionPool.releaseConnection(con);
            }
        }
    }

    /**
     * Servizio: GeneraStoricoEReportOre (lato Tutor)
     * Restituisce totale lezioni completate, totale ore svolte e compenso totale maturato.
     */
    public Map<String, Object> generaReportOreTutor(int idTutor) throws SQLException {
        String sql = "SELECT s.OraInizio, s.OraFine, p.Tariffa " +
                "FROM Prenotazione p " +
                "JOIN Slot_Disponibilita s ON p.IDSlot = s.IDSlot " +
                "WHERE s.IDTutor = ? AND p.Stato = 'Completata'";

        int lezioniCompletate = 0;
        double totaleOre = 0.0;
        BigDecimal guadagnoTotale = BigDecimal.ZERO;

        Connection con = null;
        try {
            con = ConnectionPool.getConnection();
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, idTutor);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        lezioniCompletate++;
                        double ore = calcolaOre(rs.getTime("OraInizio"), rs.getTime("OraFine"));
                        totaleOre += ore;
                        BigDecimal tariffa = rs.getBigDecimal("Tariffa");
                        if (tariffa != null) {
                            guadagnoTotale = guadagnoTotale.add(
                                    tariffa.multiply(BigDecimal.valueOf(ore)).setScale(2, RoundingMode.HALF_UP)
                            );
                        }
                    }
                }
            }
            Map<String, Object> report = new HashMap<>();
            report.put("lezioniCompletate", lezioniCompletate);
            report.put("totaleOre", Math.round(totaleOre * 100.0) / 100.0);
            report.put("guadagnoTotale", guadagnoTotale);
            return report;
        } finally {
            if (con != null) {
                ConnectionPool.releaseConnection(con);
            }
        }
    }

    public boolean doDelete(int idPrenotazione) throws SQLException {
        String selectSql = "SELECT IDSlot, Stato FROM Prenotazione WHERE IDPrenotazione = ? FOR UPDATE";
        String deleteSql = "DELETE FROM Prenotazione WHERE IDPrenotazione = ?";
        String freeSlotSql = "UPDATE Slot_Disponibilita SET StatoSlot = 'Disponibile' WHERE IDSlot = ?";

        Connection con = null;

        try {
            con = ConnectionPool.getConnection();
            con.setAutoCommit(false);

            int idSlot;
            String stato;

            try (PreparedStatement psSel = con.prepareStatement(selectSql)) {
                psSel.setInt(1, idPrenotazione);
                try (ResultSet rs = psSel.executeQuery()) {
                    if (!rs.next()) {
                        con.rollback();
                        return false;
                    }
                    idSlot = rs.getInt("IDSlot");
                    stato = rs.getString("Stato");
                }
            }

            try (PreparedStatement psDel = con.prepareStatement(deleteSql)) {
                psDel.setInt(1, idPrenotazione);
                if (psDel.executeUpdate() == 0) {
                    con.rollback();
                    return false;
                }
            }

            if ("In Attesa".equals(stato) || "Confermata".equals(stato)) {
                try (PreparedStatement psSlot = con.prepareStatement(freeSlotSql)) {
                    psSlot.setInt(1, idSlot);
                    psSlot.executeUpdate();
                }
            }

            con.commit();
            return true;

        } catch (SQLException e) {
            if (con != null) con.rollback();
            throw e;
        } finally {
            if (con != null) {
                con.setAutoCommit(true);
                ConnectionPool.releaseConnection(con);
            }
        }
    }

    private double calcolaOre(Time inizio, Time fine) {
        if (inizio == null || fine == null) return 0.0;
        long minuti = Duration.between(inizio.toLocalTime(), fine.toLocalTime()).toMinutes();
        return Math.round((minuti / 60.0) * 100.0) / 100.0;
    }

    private Prenotazione extractFromResultSet(ResultSet rs) throws SQLException {
        return new Prenotazione(
                rs.getInt("IDPrenotazione"),
                rs.getTimestamp("DataPrenotazione"),
                rs.getString("ModalitaScelta"),
                rs.getBigDecimal("Tariffa"),
                rs.getString("Stato"),
                rs.getInt("IDRichiedente"),
                rs.getInt("IDSlot"),
                rs.getInt("IDMateria")
        );
    }
}