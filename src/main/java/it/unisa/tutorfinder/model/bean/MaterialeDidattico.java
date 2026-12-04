package it.unisa.tutorfinder.model.bean;

import java.io.Serializable;
import java.sql.Timestamp;

public class MaterialeDidattico implements Serializable {
    private static final long serialVersionUID = 1L;

    private int idMateriale;
    private String titolo;
    private String percorsoFile;
    private String formato;
    private Timestamp dataCaricamento;
    private int idTutor;
    private int idRichiedente;

    public MaterialeDidattico() {}

    public MaterialeDidattico(int idMateriale, String titolo, String percorsoFile, String formato,
                              Timestamp dataCaricamento, int idTutor, int idRichiedente) {
        this.idMateriale = idMateriale;
        this.titolo = titolo;
        this.percorsoFile = percorsoFile;
        this.formato = formato;
        this.dataCaricamento = dataCaricamento;
        this.idTutor = idTutor;
        this.idRichiedente = idRichiedente;
    }

    public int getIdMateriale() { return idMateriale; }
    public void setIdMateriale(int idMateriale) { this.idMateriale = idMateriale; }

    public String getTitolo() { return titolo; }
    public void setTitolo(String titolo) { this.titolo = titolo; }

    public String getPercorsoFile() { return percorsoFile; }
    public void setPercorsoFile(String percorsoFile) { this.percorsoFile = percorsoFile; }

    public String getFormato() { return formato; }
    public void setFormato(String formato) { this.formato = formato; }

    public Timestamp getDataCaricamento() { return dataCaricamento; }
    public void setDataCaricamento(Timestamp dataCaricamento) { this.dataCaricamento = dataCaricamento; }

    public int getIdTutor() { return idTutor; }
    public void setIdTutor(int idTutor) { this.idTutor = idTutor; }

    public int getIdRichiedente() { return idRichiedente; }
    public void setIdRichiedente(int idRichiedente) { this.idRichiedente = idRichiedente; }

    @Override
    public String toString() {
        return "MaterialeDidattico{" +
                "idMateriale=" + idMateriale +
                ", titolo='" + titolo + '\'' +
                ", formato='" + formato + '\'' +
                ", dataCaricamento=" + dataCaricamento +
                ", idTutor=" + idTutor +
                ", idRichiedente=" + idRichiedente +
                '}';
    }
}