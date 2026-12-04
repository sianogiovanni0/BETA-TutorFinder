package it.unisa.tutorfinder.model.bean;

import java.io.Serializable;
import java.math.BigDecimal;
import java.sql.Timestamp;

public class Prenotazione implements Serializable {
    private static final long serialVersionUID = 1L;

    private int idPrenotazione;
    private Timestamp dataPrenotazione;
    private String modalitaScelta; // 'Online', 'In Presenza'
    private BigDecimal tariffa;
    private String stato; // 'In Attesa', 'Confermata', 'Completata', 'Annullata'
    private int idRichiedente;
    private int idSlot;
    private int idMateria;

    public Prenotazione() {}

    public Prenotazione(int idPrenotazione, Timestamp dataPrenotazione, String modalitaScelta, BigDecimal tariffa,
                        String stato, int idRichiedente, int idSlot, int idMateria) {
        this.idPrenotazione = idPrenotazione;
        this.dataPrenotazione = dataPrenotazione;
        this.modalitaScelta = modalitaScelta;
        this.tariffa = tariffa;
        this.stato = stato;
        this.idRichiedente = idRichiedente;
        this.idSlot = idSlot;
        this.idMateria = idMateria;
    }

    public int getIdPrenotazione() { return idPrenotazione; }
    public void setIdPrenotazione(int idPrenotazione) { this.idPrenotazione = idPrenotazione; }

    public Timestamp getDataPrenotazione() { return dataPrenotazione; }
    public void setDataPrenotazione(Timestamp dataPrenotazione) { this.dataPrenotazione = dataPrenotazione; }

    public String getModalitaScelta() { return modalitaScelta; }
    public void setModalitaScelta(String modalitaScelta) { this.modalitaScelta = modalitaScelta; }

    public BigDecimal getTariffa() { return tariffa; }
    public void setTariffa(BigDecimal tariffa) { this.tariffa = tariffa; }

    public String getStato() { return stato; }
    public void setStato(String stato) { this.stato = stato; }

    public int getIdRichiedente() { return idRichiedente; }
    public void setIdRichiedente(int idRichiedente) { this.idRichiedente = idRichiedente; }

    public int getIdSlot() { return idSlot; }
    public void setIdSlot(int idSlot) { this.idSlot = idSlot; }

    public int getIdMateria() { return idMateria; }
    public void setIdMateria(int idMateria) { this.idMateria = idMateria; }

    @Override
    public String toString() {
        return "Prenotazione{" +
                "idPrenotazione=" + idPrenotazione +
                ", dataPrenotazione=" + dataPrenotazione +
                ", modalitaScelta='" + modalitaScelta + '\'' +
                ", tariffa=" + tariffa +
                ", stato='" + stato + '\'' +
                ", idRichiedente=" + idRichiedente +
                ", idSlot=" + idSlot +
                ", idMateria=" + idMateria +
                '}';
    }
}