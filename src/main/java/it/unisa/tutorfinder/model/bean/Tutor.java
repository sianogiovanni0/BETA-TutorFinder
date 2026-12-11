package it.unisa.tutorfinder.model.bean;

import java.math.BigDecimal;
import java.sql.Date;
import java.util.ArrayList;
import java.util.List;

public class Tutor extends Utente {
    private static final long serialVersionUID = 1L;

    private BigDecimal tariffaOraria;
    private String modalitaSupportate; // 'Online', 'In Presenza', 'Entrambe'
    private BigDecimal mediaValutazione;
    private List<String> materieInsegnate; // Lista di appoggio per mostrare i nomi delle materie nella UI

    public Tutor() {
        super();
        this.materieInsegnate = new ArrayList<>();
    }

    public Tutor(int idUtente, String nome, String cognome, String email, String password, Date dataDiNascita, String bio,
                 BigDecimal tariffaOraria, String modalitaSupportate, BigDecimal mediaValutazione) {
        super(idUtente, nome, cognome, email, password, dataDiNascita, bio);
        this.tariffaOraria = tariffaOraria;
        this.modalitaSupportate = modalitaSupportate;
        this.mediaValutazione = mediaValutazione;
        this.materieInsegnate = new ArrayList<>();
    }

    public BigDecimal getTariffaOraria() { return tariffaOraria; }
    public void setTariffaOraria(BigDecimal tariffaOraria) { this.tariffaOraria = tariffaOraria; }

    public String getModalitaSupportate() { return modalitaSupportate; }
    public void setModalitaSupportate(String modalitaSupportate) { this.modalitaSupportate = modalitaSupportate; }

    public BigDecimal getMediaValutazione() { return mediaValutazione; }
    public void setMediaValutazione(BigDecimal mediaValutazione) { this.mediaValutazione = mediaValutazione; }

    public List<String> getMaterieInsegnate() { return materieInsegnate; }
    public void setMaterieInsegnate(List<String> materieInsegnate) { this.materieInsegnate = materieInsegnate; }

    @Override
    public String toString() {
        return "Tutor{" +
                "idUtente=" + getIdUtente() +
                ", nome='" + getNome() + '\'' +
                ", cognome='" + getCognome() + '\'' +
                ", tariffaOraria=" + tariffaOraria +
                ", modalitaSupportate='" + modalitaSupportate + '\'' +
                ", mediaValutazione=" + mediaValutazione +
                '}';
    }
}