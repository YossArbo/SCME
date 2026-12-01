/*
 * Autor: Miguel Ángel Aguilar Carrillo
 * Fecha de creación: 29/12/2026
 * Fecha de modificación: 01/12/2026
 * Descripción: Área clínica disponible para asignación de estudiantes y cursos.
 */

package mx.uv.fei.scme.dominio.pojo;

public class Area {

    private int idArea;
    private String codigo;
    private String nombre;
    private int cupo;

    public Area() {}

    public Area(int idArea, String codigo, String nombre, int cupo) {
        this.idArea = idArea;
        this.codigo = codigo;
        this.nombre = nombre;
        this.cupo = cupo;
    }

    public int getIdArea() {
        return idArea;
    }

    public void setIdArea(int idArea) {
        this.idArea = idArea;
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

    public int getCupo() {
        return cupo;
    }

    public void setCupo(int cupo) {
        this.cupo = cupo;
    }
}
