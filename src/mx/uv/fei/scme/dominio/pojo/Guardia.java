/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
/*
 * Autor: Heli Yosseline Arroyo Bonilla
 * Fecha de creación: 30/11/2026
 * Fecha de modificación: 30/11/2026
 * Descripción: Guardia que se puede asignar a los estudiantes.
 */

package mx.uv.fei.scme.dominio.pojo;

import java.time.LocalDate;
import java.time.LocalTime;

public class Guardia {

    private int idGuardia;
    private LocalDate diaCubierto;
    private LocalTime horaEntrada;
    private LocalTime horaSalida;
    private LocalDate fechaEliminacion;

    public Guardia() {}

    public Guardia(int idGuardia, LocalDate diaCubierto, LocalTime horaEntrada,
            LocalTime horaSalida, LocalDate fechaEliminacion) {
        this.idGuardia = idGuardia;
        this.diaCubierto = diaCubierto;
        this.horaEntrada = horaEntrada;
        this.horaSalida = horaSalida;
        this.fechaEliminacion = fechaEliminacion;
    }

    public int getIdGuardia() {
        return idGuardia;
    }

    public void setIdGuardia(int idGuardia) {
        this.idGuardia = idGuardia;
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

    public LocalDate getFechaEliminacion() {
        return fechaEliminacion;
    }

    public void setFechaEliminacion(LocalDate fechaEliminacion) {
        this.fechaEliminacion = fechaEliminacion;
    }
}