/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
/*
 * Autor: Heli Yosseline Arroyo Bonilla
 * Fecha de creación: 29/11/2026
 * Fecha de modificación: 30/11/2026
 * Descripción: Resultado de un intento de inicio de sesión.
 */

package mx.uv.fei.scme.dominio.pojo;

public class Autenticacion {

    private boolean credencialesCorrectas;
    private String mensaje;
    private Personal personal;
    private Estudiante estudiante;

    public Autenticacion() {}

    public Autenticacion(boolean credencialesCorrectas, String mensaje, Personal personal) {
        this.credencialesCorrectas = credencialesCorrectas;
        this.mensaje = mensaje;
        this.personal = personal;
    }

    public Autenticacion(boolean credencialesCorrectas, String mensaje, Estudiante estudiante) {
        this.credencialesCorrectas = credencialesCorrectas;
        this.mensaje = mensaje;
        this.estudiante = estudiante;
    }

    public boolean isCredencialesCorrectas() {
        return credencialesCorrectas;
    }

    public void setCredencialesCorrectas(boolean credencialesCorrectas) {
        this.credencialesCorrectas = credencialesCorrectas;
    }

    public String getMensaje() {
        return mensaje;
    }

    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
    }

    public Personal getPersonal() {
        return personal;
    }

    public void setPersonal(Personal personal) {
        this.personal = personal;
    }

    public Estudiante getEstudiante() {
        return estudiante;
    }

    public void setEstudiante(Estudiante estudiante) {
        this.estudiante = estudiante;
    }
}