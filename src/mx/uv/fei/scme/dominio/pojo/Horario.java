/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/*
 * Autor: Heli Yosseline Arroyo Bonilla
 * Fecha de creación: 01/12/2026
 * Fecha de modificación: 06/12/2026
 * Descripción: Representa un día y su rango de horas dentro de un horario reutilizable.
 */

package mx.uv.fei.scme.dominio.pojo;

import java.time.LocalTime;

public class Horario {

    private int idHorario;
    private String diaSemana;
    private LocalTime horaEntrada;
    private LocalTime horaSalida;

    public Horario() {}

    public Horario(String diaSemana, LocalTime horaEntrada, LocalTime horaSalida) {
        this.diaSemana = diaSemana;
        this.horaEntrada = horaEntrada;
        this.horaSalida = horaSalida;
    }

    public int getIdHorario() {
        return idHorario;
    }

    public void setIdHorario(int idHorario) {
        this.idHorario = idHorario;
    }

    public String getDiaSemana() {
        return diaSemana;
    }

    public void setDiaSemana(String diaSemana) {
        this.diaSemana = diaSemana;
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
}
