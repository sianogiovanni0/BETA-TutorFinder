package it.unisa.tutorfinder.model.bean;

import java.sql.Date;

public class Richiedente extends Utente {
    private static final long serialVersionUID = 1L;

    private int annoIscrizione;
    private String corsoDiLaurea;

    public Richiedente() {
        super();
    }

    public Richiedente(int idUtente, String nome, String cognome, String email, String password, Date dataDiNascita, String bio,
                       int annoIscrizione, String corsoDiLaurea) {
        super(idUtente, nome, cognome, email, password, dataDiNascita, bio);
        this.annoIscrizione = annoIscrizione;
        this.corsoDiLaurea = corsoDiLaurea;
    }

    public int getAnnoIscrizione() { return annoIscrizione; }
    public void setAnnoIscrizione(int annoIscrizione) { this.annoIscrizione = annoIscrizione; }

    public String getCorsoDiLaurea() { return corsoDiLaurea; }
    public void setCorsoDiLaurea(String corsoDiLaurea) { this.corsoDiLaurea = corsoDiLaurea; }

    @Override
    public String toString() {
        return "Richiedente{" +
                "idUtente=" + getIdUtente() +
                ", nome='" + getNome() + '\'' +
                ", cognome='" + getCognome() + '\'' +
                ", annoIscrizione=" + annoIscrizione +
                ", corsoDiLaurea='" + corsoDiLaurea + '\'' +
                '}';
    }
}