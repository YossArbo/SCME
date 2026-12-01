/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
/*
 * Autor: heyoa
 * Fecha de creación: 30/11/2026
 * Fecha de modificación: 30/11/2026
 * Descripción: Registro de asistencia de un estudiante en un día.
 */

package mx.uv.fei.scme.dominio.pojo;

import java.time.LocalDate;
import java.time.LocalTime;

public class Asistencia {

    private int idAsistencia;
    private int idEstudiante;
    private LocalDate diaCubierto;
    private LocalTime horaEntrada;
    private LocalTime horaSalida;
    private boolean extemporanea;

    public Asistencia() {}

    public Asistencia(int idAsistencia, int idEstudiante, LocalDate diaCubierto,
            LocalTime horaEntrada, LocalTime horaSalida, boolean extemporanea) {
        this.idAsistencia = idAsistencia;
        this.idEstudiante = idEstudiante;
        this.diaCubierto = diaCubierto;
        this.horaEntrada = horaEntrada;
        this.horaSalida = horaSalida;
        this.extemporanea = extemporanea;
    }

    public int getIdAsistencia() {
        return idAsistencia;
    }

    public void setIdAsistencia(int idAsistencia) {
        this.idAsistencia = idAsistencia;
    }

    public int getIdEstudiante() {
        return idEstudiante;
    }

    public void setIdEstudiante(int idEstudiante) {
        this.idEstudiante = idEstudiante;
    }

    public LocalDate getDiaCubierto() {
        return diaCubierto;
    }

    public void setDiaCubierto(LocalDate diaCubierto) {
        this.diaCubierto = diaCubierto;
    }

    public LocalTime getHoraEntrada() {
        return horaEntrada;
    }

    public void setHoraEntrada(LocalTime horaEntrada) {
        this.horaEntrada = horaEntrada;
    }

    public LocalTime getHoraSalida() {
        return horaSalida;
    }

    public void setHoraSalida(LocalTime horaSalida) {
        this.horaSalida = horaSalida;
    }

    public boolean isExtemporanea() {
        return extemporanea;
    }

    public void setExtemporanea(boolean extemporanea) {
        this.extemporanea = extemporanea;
    }
}