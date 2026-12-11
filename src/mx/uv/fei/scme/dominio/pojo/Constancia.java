/*
 * Autor: Miguel Ángel Aguilar Carrillo
 * Fecha de creación: 29/12/2026
 * Fecha de modificación: 07/12/2026
 * Descripción: Constancia asociada a la inscripción de un estudiante en un curso.
 */

package mx.uv.fei.scme.dominio.pojo;

public class Constancia {

    private int idInscripcion;
    private byte[] documento;
    private EstadoConstancia estado;
    private String folio;
    private String comentarios;
    private int idPeriodo;
    private String matriculaEstudiante;
    private String nombreEstudiante;
    private String nombreCurso;
    private String areaEstudiante;

    public Constancia() {}

    public Constancia(int idInscripcion, EstadoConstancia estado, String folio, int idPeriodo) {
        this.idInscripcion = idInscripcion;
        this.estado = estado;
        this.folio = folio;
        this.idPeriodo = idPeriodo;
    }

    public int getIdInscripcion() {
        return idInscripcion;
    }

    public void setIdInscripcion(int idInscripcion) {
        this.idInscripcion = idInscripcion;
    }

    public byte[] getDocumento() {
        return documento;
    }

    public void setDocumento(byte[] documento) {
        this.documento = documento;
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

    public String getComentarios() {
        return comentarios;
    }

    public void setComentarios(String comentarios) {
        this.comentarios = comentarios;
    }

    public int getIdPeriodo() {
        return idPeriodo;
    }

    public void setIdPeriodo(int idPeriodo) {
        this.idPeriodo = idPeriodo;
    }

    public String getMatriculaEstudiante() {
        return matriculaEstudiante;
    }

    public void setMatriculaEstudiante(String matriculaEstudiante) {
        this.matriculaEstudiante = matriculaEstudiante;
    }

    public String getNombreEstudiante() {
        return nombreEstudiante;
    }

    public void setNombreEstudiante(String nombreEstudiante) {
        this.nombreEstudiante = nombreEstudiante;
    }

    public String getNombreCurso() {
        return nombreCurso;
    }

    public void setNombreCurso(String nombreCurso) {
        this.nombreCurso = nombreCurso;
    }

    public String getAreaEstudiante() {
        return areaEstudiante;
    }

    public void setAreaEstudiante(String areaEstudiante) {
        this.areaEstudiante = areaEstudiante;
    }
}
