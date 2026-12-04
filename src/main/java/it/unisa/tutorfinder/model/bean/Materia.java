package it.unisa.tutorfinder.model.bean;

import java.io.Serializable;

public class Materia implements Serializable {
    private static final long serialVersionUID = 1L;

    private int idMateria;
    private String nomeMateria;
    private String corsoDiLaurea;

    public Materia() {}

    public Materia(int idMateria, String nomeMateria, String corsoDiLaurea) {
        this.idMateria = idMateria;
        this.nomeMateria = nomeMateria;
        this.corsoDiLaurea = corsoDiLaurea;
    }

    public int getIdMateria() { return idMateria; }
    public void setIdMateria(int idMateria) { this.idMateria = idMateria; }

    public String getNomeMateria() { return nomeMateria; }
    public void setNomeMateria(String nomeMateria) { this.nomeMateria = nomeMateria; }

    public String getCorsoDiLaurea() { return corsoDiLaurea; }
    public void setCorsoDiLaurea(String corsoDiLaurea) { this.corsoDiLaurea = corsoDiLaurea; }

    @Override
    public String toString() {
        return "Materia{" +
                "idMateria=" + idMateria +
                ", nomeMateria='" + nomeMateria + '\'' +
                ", corsoDiLaurea='" + corsoDiLaurea + '\'' +
                '}';
    }
}