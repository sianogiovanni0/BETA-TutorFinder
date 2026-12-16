package it.unisa.tutorfinder.model.bean;

import java.io.Serializable;
import java.sql.Date;

public class Recensione implements Serializable {
    private static final long serialVersionUID = 1L;

    private int idRecensione;
    private int voto;
    private String commento;
    private Date data;
    private int idPrenotazione;

    public Recensione() {}

    public Recensione(int voto, String commento, Date data, int idPrenotazione) {
        this.voto = voto;
        this.commento = commento;
        this.data = data;
        this.idPrenotazione = idPrenotazione;
    }

    public Recensione(int idRecensione, int voto, String commento, Date data, int idPrenotazione) {
        this.idRecensione = idRecensione;
        this.voto = voto;
        this.commento = commento;
        this.data = data;
        this.idPrenotazione = idPrenotazione;
    }

    public int getIdRecensione() { return idRecensione; }
    public void setIdRecensione(int idRecensione) { this.idRecensione = idRecensione; }

    public int getVoto() { return voto; }
    public void setVoto(int voto) { this.voto = voto; }

    public String getCommento() { return commento; }
    public void setCommento(String commento) { this.commento = commento; }

    public Date getData() { return data; }
    public void setData(Date data) { this.data = data; }

    public int getIdPrenotazione() { return idPrenotazione; }
    public void setIdPrenotazione(int idPrenotazione) { this.idPrenotazione = idPrenotazione; }

    @Override
    public String toString() {
        return "Recensione{" +
                "idRecensione=" + idRecensione +
                ", voto=" + voto +
                ", data=" + data +
                ", idPrenotazione=" + idPrenotazione +
                '}';
    }
}