/*
 * Autor: Miguel Ángel Aguilar Carrillo
 * Fecha de creación: 29/12/2026
 * Fecha de modificación: 01/12/2026
 * Descripción: Curso del catálogo disponible para asignar a estudiantes.
 */

package mx.uv.fei.scme.dominio.pojo;

public class Curso {

    private int idCurso;
    private String codigo;
    private String nombre;
    private String descripcion;
    private int cupo;

    public Curso() {}

    public Curso(int idCurso, String codigo, String nombre, String descripcion, int cupo) {
        this.idCurso = idCurso;
        this.codigo = codigo;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.cupo = cupo;
    }

    public int getIdCurso() {
        return idCurso;
    }

    public void setIdCurso(int idCurso) {
        this.idCurso = idCurso;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public int getCupo() {
        return cupo;
    }

    public void setCupo(int cupo) {
        this.cupo = cupo;
    }
}
