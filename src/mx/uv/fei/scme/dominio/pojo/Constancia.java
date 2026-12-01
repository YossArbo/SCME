/*
 * Autor: Miguel Ángel Aguilar Carrillo
 * Fecha de creación: 29/12/2026
 * Fecha de modificación: 01/12/2026
 * Descripción: Constancia asociada a la inscripción de un estudiante en un curso.
 */

package mx.uv.fei.scme.dominio.pojo;

public class Constancia {

    private int idInscripcion;
    private EstadoConstancia estado;
    private String folio;
    private String periodo;

    public Constancia() {}

    public Constancia(int idInscripcion, EstadoConstancia estado, String folio, String periodo) {
        this.idInscripcion = idInscripcion;
        this.estado = estado;
        this.folio = folio;
        this.periodo = periodo;
    }

    public int getIdInscripcion() {
        return idInscripcion;
    }

    public void setIdInscripcion(int idInscripcion) {
        this.idInscripcion = idInscripcion;
    }

    public EstadoConstancia getEstado() {
        return estado;
    }

    public void setEstado(EstadoConstancia estado) {
        this.estado = estado;
    }

    public String getFolio() {
        return folio;
    }

    public void setFolio(String folio) {
        this.folio = folio;
    }

    public String getPeriodo() {
        return periodo;
    }

    public void setPeriodo(String periodo) {
        this.periodo = periodo;
    }
}
