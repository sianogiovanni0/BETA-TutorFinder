package it.unisa.tutorfinder.model.bean;

import java.io.Serializable;

public class Insegnare implements Serializable {
    private static final long serialVersionUID = 1L;

    private int idTutor;
    private int idMateria;

    public Insegnare() {}

    public Insegnare(int idTutor, int idMateria) {
        this.idTutor = idTutor;
        this.idMateria = idMateria;
    }

    public int getIdTutor() { return idTutor; }
    public void setIdTutor(int idTutor) { this.idTutor = idTutor; }

    public int getIdMateria() { return idMateria; }
    public void setIdMateria(int idMateria) { this.idMateria = idMateria; }

    @Override
    public String toString() {
        return "Insegnare{" +
                "idTutor=" + idTutor +
                ", idMateria=" + idMateria +
                '}';
    }
}