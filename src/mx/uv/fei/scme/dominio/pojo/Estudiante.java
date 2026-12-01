/*
 * Autor: Miguel Ángel Aguilar Carrillo
 * Fecha de creación: 29/12/2026
 * Fecha de modificación: 01/12/2026
 * Descripción: Estudiante registrado en la clínica.
 */

package mx.uv.fei.scme.dominio.pojo;

import java.time.LocalDate;

public class Estudiante extends Usuario {

    private String matricula;
    private LocalDate fechaInactivacion;
    private Integer idTutor;
    private Integer idHorario;
    private Integer idArea;

    public Estudiante() {}

    public String getMatricula() {
        return matricula;
    }

    public void setMatricula(String matricula) {
        this.matricula = matricula;
    }

    public LocalDate getFechaInactivacion() {
        return fechaInactivacion;
    }

    public void setFechaInactivacion(LocalDate fechaInactivacion) {
        this.fechaInactivacion = fechaInactivacion;
    }

    public Integer getIdTutor() {
        return idTutor;
    }

    public void setIdTutor(Integer idTutor) {
        this.idTutor = idTutor;
    }

    public Integer getIdHorario() {
        return idHorario;
    }

    public void setIdHorario(Integer idHorario) {
        this.idHorario = idHorario;
    }

    public Integer getIdArea() {
        return idArea;
    }

    public void setIdArea(Integer idArea) {
        this.idArea = idArea;
    }

    public boolean isActivo() {
        return fechaInactivacion == null;
    }
}
