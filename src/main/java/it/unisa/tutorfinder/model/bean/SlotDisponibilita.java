package it.unisa.tutorfinder.model.bean;

import java.io.Serializable;
import java.sql.Date;
import java.sql.Time;

public class SlotDisponibilita implements Serializable {
    private static final long serialVersionUID = 1L;

    private int idSlot;
    private Date data;
    private Time oraInizio;
    private Time oraFine;
    private String statoSlot; // 'Disponibile', 'Occupato', 'Annullato'
    private int idTutor;

    public SlotDisponibilita() {}

    public SlotDisponibilita(int idSlot, Date data, Time oraInizio, Time oraFine, String statoSlot, int idTutor) {
        this.idSlot = idSlot;
        this.data = data;
        this.oraInizio = oraInizio;
        this.oraFine = oraFine;
        this.statoSlot = statoSlot;
        this.idTutor = idTutor;
    }

    public int getIdSlot() { return idSlot; }
    public void setIdSlot(int idSlot) { this.idSlot = idSlot; }

    public Date getData() { return data; }
    public void setData(Date data) { this.data = data; }

    public Time getOraInizio() { return oraInizio; }
    public void setOraInizio(Time oraInizio) { this.oraInizio = oraInizio; }

    public Time getOraFine() { return oraFine; }
    public void setOraFine(Time oraFine) { this.oraFine = oraFine; }

    public String getStatoSlot() { return statoSlot; }
    public void setStatoSlot(String statoSlot) { this.statoSlot = statoSlot; }

    public int getIdTutor() { return idTutor; }
    public void setIdTutor(int idTutor) { this.idTutor = idTutor; }

    @Override
    public String toString() {
        return "SlotDisponibilita{" +
                "idSlot=" + idSlot +
                ", data=" + data +
                ", oraInizio=" + oraInizio +
                ", oraFine=" + oraFine +
                ", statoSlot='" + statoSlot + '\'' +
                ", idTutor=" + idTutor +
                '}';
    }
}