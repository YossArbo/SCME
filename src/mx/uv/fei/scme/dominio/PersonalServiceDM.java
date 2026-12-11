/*
 * Autor: Heli Yosseline Arroyo Bonilla
 * Fecha de creación: 06/12/2026
 * Fecha de modificación: 11/12/2026
 * Descripción: Reglas de negocio para registrar, actualizar y eliminar personal.
 */

package mx.uv.fei.scme.dominio;

import java.security.SecureRandom;
import java.text.Normalizer;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import mx.uv.fei.scme.dominio.contrato.IPersonalDAO;
import mx.uv.fei.scme.dominio.pojo.OperacionResultado;
import mx.uv.fei.scme.dominio.pojo.Personal;
import mx.uv.fei.scme.dominio.pojo.Rol;
import mx.uv.fei.scme.excepciones.DAOException;
import mx.uv.fei.scme.modelo.dao.PersonalDAO;
import mx.uv.fei.scme.utilidad.Cifrado;
import mx.uv.fei.scme.utilidad.Utilidades;

public class PersonalServiceDM {

    private static final int LONGITUD_MAXIMA_NO_PERSONAL = 20;
    private static final int LONGITUD_MAXIMA_NOMBRE = 60;
    private static final int LONGITUD_MAXIMA_APELLIDOS = 80;
    private static final int LONGITUD_MAXIMA_TELEFONO = 10;
    private static final int LONGITUD_MAXIMA_CORREO = 100;
    private static final int LONGITUD_MAXIMA_ESPECIALIDAD = 60;

    private static final String MENSAJE_CAMPOS_INVALIDOS =
            "Por favor, complete correctamente todos los campos obligatorios";
    private static final String MENSAJE_PERSONAL_REGISTRADO =
            "El personal fue registrado exitosamente";
    private static final String MENSAJE_PERSONAL_ACTUALIZADO = "Personal modificado con éxito";
    private static final String MENSAJE_PERSONAL_ELIMINADO = "Personal eliminado exitosamente";
    private static final String MENSAJE_SOLO_COORDINADORA =
            "Solo la coordinadora puede asignar el rol de TUTOR a un docente";
    private static final String MENSAJE_SIN_NOMBRE_USUARIO =
            "No fue posible generar un nombre de usuario disponible";
    private static final String MENSAJE_ELIMINACION_PROPIA =
            "No puede eliminar su propio usuario";
    private static final String MENSAJE_CONTRATO_NULO = "El contrato es obligatorio";
    private static final String MENSAJE_ELIMINACION_COORDINADORA =
            "No es posible eliminar a la coordinadora";
    private static final String FORMATO_MENSAJE_CUENTA =
            "%s. Usuario: %s · Contraseña inicial: %s";
    private static final String FORMATO_SUFIJO_USUARIO = "%02d";

    private static final String PREFIJO_CONTRASENIA_INICIAL = "Cl1n!ca-";
    private static final String CARACTERES_CONTRASENIA =
            "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz23456789";
    private static final int LONGITUD_SUFIJO_CONTRASENIA = 4;
    private static final int LONGITUD_MAXIMA_BASE_USUARIO = 43;
    private static final int MAXIMO_SUFIJO_USUARIO = 99;
    private static final String PATRON_ESPACIOS = "\\s+";
    private static final String PATRON_MARCAS_DIACRITICAS = "\\p{M}";
    private static final String PATRON_CARACTERES_NO_VALIDOS = "[^a-z0-9]";

    private final IPersonalDAO personalDAO;
    private final SecureRandom generadorAleatorio = new SecureRandom();

    public PersonalServiceDM() {
        this(new PersonalDAO());
    }

    public PersonalServiceDM(IPersonalDAO personalDAO) {
        if (personalDAO == null) {
            throw new IllegalArgumentException(MENSAJE_CONTRATO_NULO);
        }
        this.personalDAO = personalDAO;
    }

    public List<Personal> consultarPersonalActivo() throws DAOException {
        return personalDAO.obtenerPersonalActivo();
    }

    public Optional<Personal> consultarPersonal(int idUsuario) throws DAOException {
        Optional<Personal> personal = Optional.empty();

        if (Utilidades.esEnteroPositivo(idUsuario)) {
            personal = personalDAO.buscarPorId(idUsuario);
        }

        return personal;
    }

    public OperacionResultado registrarPersonal(Personal personal) throws DAOException {
        OperacionResultado resultado;

        normalizarTelefono(personal);
        if (!esRegistrable(personal)) {
            resultado = new OperacionResultado(true, MENSAJE_CAMPOS_INVALIDOS);
        } else if (personal.getRol() == Rol.ADMINISTRATIVO) {
            personal.setEspecialidad(null);
            resultado = registrarAdministrativo(personal);
        } else {
            resultado = personalDAO.registrarPersonal(personal);
            if (!resultado.isError()) {
                resultado.setMensaje(MENSAJE_PERSONAL_REGISTRADO);
            }
        }

        return resultado;
    }

    public OperacionResultado actualizarPersonal(Personal personal, Rol rolOriginal,
            Rol rolSesion) throws DAOException {
        OperacionResultado resultado;

        normalizarTelefono(personal);
        if (!esActualizable(personal)) {
            resultado = new OperacionResultado(true, MENSAJE_CAMPOS_INVALIDOS);
        } else if (esAsignacionTutorNoAutorizada(personal, rolOriginal, rolSesion)) {
            resultado = new OperacionResultado(true, MENSAJE_SOLO_COORDINADORA);
        } else {
            if (!requiereEspecialidad(personal.getRol())) {
                personal.setEspecialidad(null);
            }
            resultado = personalDAO.actualizarPersonal(personal);
            if (!resultado.isError()) {
                resultado.setMensaje(MENSAJE_PERSONAL_ACTUALIZADO);
            }
        }

        return resultado;
    }

    public OperacionResultado eliminarPersonal(int idUsuario, int idUsuarioSesion,
            Rol rolObjetivo) throws DAOException {
        OperacionResultado resultado;

        if (!Utilidades.esEnteroPositivo(idUsuario)) {
            resultado = new OperacionResultado(true, MENSAJE_CAMPOS_INVALIDOS);
        } else if (idUsuario == idUsuarioSesion) {
            resultado = new OperacionResultado(true, MENSAJE_ELIMINACION_PROPIA);
        } else if (rolObjetivo == Rol.COORDINADORA) {
            resultado = new OperacionResultado(true, MENSAJE_ELIMINACION_COORDINADORA);
        } else {
            resultado = personalDAO.eliminarPersonal(idUsuario);
            if (!resultado.isError()) {
                resultado.setMensaje(MENSAJE_PERSONAL_ELIMINADO);
            }
        }

        return resultado;
    }

    private OperacionResultado registrarAdministrativo(Personal personal) throws DAOException {
        OperacionResultado resultado;
        String nombreUsuario = generarNombreUsuario(personal);

        if (nombreUsuario == null) {
            resultado = new OperacionResultado(true, MENSAJE_SIN_NOMBRE_USUARIO);
        } else {
            String contraseniaInicial = generarContraseniaInicial();
            personal.setNombreUsuario(nombreUsuario);
            personal.setContrasenia(Cifrado.generarCifradoSHA256(contraseniaInicial));
            resultado = personalDAO.registrarPersonal(personal);
            if (!resultado.isError()) {
                resultado.setMensaje(String.format(FORMATO_MENSAJE_CUENTA,
                        MENSAJE_PERSONAL_REGISTRADO, nombreUsuario, contraseniaInicial));
            }
        }

        return resultado;
    }

    private boolean esRegistrable(Personal personal) {
        return sonDatosBasicosValidos(personal)
                && (personal.getRol() == Rol.DOCENTE || personal.getRol() == Rol.ADMINISTRATIVO)
                && esEspecialidadValida(personal);
    }

    private boolean esActualizable(Personal personal) {
        return sonDatosBasicosValidos(personal)
                && Utilidades.esEnteroPositivo(personal.getIdUsuario())
                && personal.getRol() != null
                && esEspecialidadValida(personal);
    }

    private void normalizarTelefono(Personal personal) {
        if (personal != null && personal.getTelefono() != null) {
            personal.setTelefono(personal.getTelefono().replaceAll(PATRON_ESPACIOS, ""));
        }
    }

    private boolean sonDatosBasicosValidos(Personal personal) {
        boolean sonValidos = false;

        if (personal != null) {
            sonValidos = esNoPersonalNombreYApellidosValidos(personal)
                    && esContactoValido(personal);
        }

        return sonValidos;
    }

    private boolean esNoPersonalNombreYApellidosValidos(Personal personal) {
        boolean noPersonalValido = Utilidades.esNumeroPersonalValido(personal.getNoPersonal())
                && personal.getNoPersonal().trim().length() <= LONGITUD_MAXIMA_NO_PERSONAL;
        boolean nombreValido = Utilidades.esNombreValido(personal.getNombre())
                && personal.getNombre().trim().length() <= LONGITUD_MAXIMA_NOMBRE;
        boolean apellidosValidos = Utilidades.esNombreValido(personal.getApellidos())
                && personal.getApellidos().trim().length() <= LONGITUD_MAXIMA_APELLIDOS;

        return noPersonalValido && nombreValido && apellidosValidos;
    }

    private boolean esContactoValido(Personal personal) {
        boolean telefonoValido = Utilidades.esTelefonoValido(personal.getTelefono())
                && personal.getTelefono().trim().length() <= LONGITUD_MAXIMA_TELEFONO;
        boolean correoValido = Utilidades.esCorreoValido(personal.getCorreo())
                && personal.getCorreo().trim().length() <= LONGITUD_MAXIMA_CORREO;

        return telefonoValido && correoValido;
    }

    private boolean esEspecialidadValida(Personal personal) {
        boolean esValida = true;

        if (requiereEspecialidad(personal.getRol())) {
            esValida = Utilidades.esNombreValido(personal.getEspecialidad())
                    && personal.getEspecialidad().trim().length()
                            <= LONGITUD_MAXIMA_ESPECIALIDAD;
        }

        return esValida;
    }

    private boolean requiereEspecialidad(Rol rol) {
        return rol == Rol.DOCENTE || rol == Rol.TUTOR;
    }

    private boolean esAsignacionTutorNoAutorizada(Personal personal, Rol rolOriginal,
            Rol rolSesion) {
        return personal.getRol() == Rol.TUTOR && rolOriginal != Rol.TUTOR
                && (rolOriginal != Rol.DOCENTE || rolSesion != Rol.COORDINADORA);
    }

    private String generarNombreUsuario(Personal personal) throws DAOException {
        String base = construirBaseUsuario(personal);
        String candidato = base.isEmpty() ? null : base;
        int sufijo = 0;

        while (candidato != null && personalDAO.existeNombreUsuario(candidato)) {
            sufijo++;
            if (sufijo > MAXIMO_SUFIJO_USUARIO) {
                candidato = null;
            } else {
                candidato = base + String.format(FORMATO_SUFIJO_USUARIO, sufijo);
            }
        }

        return candidato;
    }

    private String construirBaseUsuario(Personal personal) {
        String nombre = quitarAcentos(personal.getNombre().trim());
        String primerApellido =
                quitarAcentos(personal.getApellidos().trim().split(PATRON_ESPACIOS)[0]);
        String inicial = nombre.isEmpty() ? "" : nombre.substring(0, 1);
        String base = (inicial + primerApellido)
                .toLowerCase(Locale.ROOT)
                .replaceAll(PATRON_CARACTERES_NO_VALIDOS, "");

        return base.length() > LONGITUD_MAXIMA_BASE_USUARIO
                ? base.substring(0, LONGITUD_MAXIMA_BASE_USUARIO) : base;
    }

    private String quitarAcentos(String texto) {
        return Normalizer.normalize(texto, Normalizer.Form.NFD)
                .replaceAll(PATRON_MARCAS_DIACRITICAS, "");
    }

    private String generarContraseniaInicial() {
        StringBuilder contrasenia = new StringBuilder(PREFIJO_CONTRASENIA_INICIAL);

        for (int posicion = 0; posicion < LONGITUD_SUFIJO_CONTRASENIA; posicion++) {
            contrasenia.append(CARACTERES_CONTRASENIA.charAt(
                    generadorAleatorio.nextInt(CARACTERES_CONTRASENIA.length())));
        }

        return contrasenia.toString();
    }
}