/*
 * Autor: Miguel Ángel Aguilar Carrillo
 * Fecha de creación: 07/12/2026
 * Fecha de modificación: 07/12/2026
 * Descripción: Centraliza los mensajes genéricos de operación y error para los DAO.
 */

package mx.uv.fei.scme.modelo.dao;

public final class MensajesDAO {

    public static final String ERROR_CONEXION = "Error de conexión con la base de datos";

    private MensajesDAO() {}

    public static String mensajeRegistrado(String entidad) {
        return "El " + entidad + " ha sido registrado correctamente";
    }

    public static String mensajeActualizado(String entidad) {
        return "El " + entidad + " ha sido actualizado correctamente";
    }

    public static String mensajeEliminado(String entidad) {
        return "El " + entidad + " ha sido eliminado correctamente";
    }

    public static String mensajeNoRegistrado(String entidad) {
        return "No fue posible registrar " + entidad;
    }

    public static String mensajeNoEncontrado(String entidad) {
        return "No se encontró " + entidad;
    }

    public static String mensajeErrorConsulta(String entidad) {
        return "Error al consultar " + entidad;
    }

    public static String mensajeErrorGuardado(String entidad) {
        return "Error al guardar " + entidad;
    }

    public static String mensajeErrorReversion(String entidad) {
        return "Error al revertir " + entidad;
    }
}
