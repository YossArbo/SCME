/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
/*
 * Autor:  Heli Yosseline Arroyo Bonilla
 * Fecha de creación: 29/11/2026
 * Fecha de modificación: 30/11/2026
 * Descripción: Reglas de negocio para el inicio de sesión.
 */

package mx.uv.fei.scme.dominio;

import java.util.Optional;
import mx.uv.fei.scme.dominio.contrato.IAutenticacionDAO;
import mx.uv.fei.scme.dominio.pojo.Autenticacion;
import mx.uv.fei.scme.dominio.pojo.Estudiante;
import mx.uv.fei.scme.dominio.pojo.Personal;
import mx.uv.fei.scme.dominio.pojo.Rol;
import mx.uv.fei.scme.excepciones.DAOException;
import mx.uv.fei.scme.modelo.dao.AutenticacionDAO;
import mx.uv.fei.scme.utilidad.Cifrado;

public class AutenticacionServiceDM {

    private static final String MENSAJE_CAMPOS_INVALIDOS =
            "Por favor, complete correctamente todos los campos obligatorios";
    private static final String MENSAJE_CREDENCIALES_INCORRECTAS =
            "Usuario o contraseña incorrectos";
    private static final String MENSAJE_BIENVENIDA = "Bienvenido(a) al sistema, ";
    private static final String MENSAJE_CONTRATO_NULO = "El contrato es obligatorio";

    private final IAutenticacionDAO autenticacionDAO;

    public AutenticacionServiceDM() {
        this(new AutenticacionDAO());
    }

    public AutenticacionServiceDM(IAutenticacionDAO autenticacionDAO) {
        if (autenticacionDAO == null) {
            throw new IllegalArgumentException(MENSAJE_CONTRATO_NULO);
        }
        this.autenticacionDAO = autenticacionDAO;
    }

    public Autenticacion verificarCredenciales(String nombreUsuario, String contrasenia)
            throws DAOException {
        Autenticacion respuesta =
                new Autenticacion(false, MENSAJE_CAMPOS_INVALIDOS, (Personal) null);

        if (tieneTexto(nombreUsuario) && tieneTexto(contrasenia)) {
            String usuarioLimpio = nombreUsuario.trim();
            String contraseniaCifrada = Cifrado.generarCifradoSHA256(contrasenia);
            Optional<Personal> personal = autenticacionDAO.buscarPorCredenciales(
                    usuarioLimpio, contraseniaCifrada);
            if (personal.isPresent() && tieneAcceso(personal.get())) {
                respuesta = new Autenticacion(true,
                        MENSAJE_BIENVENIDA + personal.get().getNombre(), personal.get());
            } else {
                Optional<Estudiante> estudiante =
                        autenticacionDAO.buscarEstudiantePorCredenciales(
                                usuarioLimpio, contraseniaCifrada);
                if (estudiante.isPresent()) {
                    respuesta = new Autenticacion(true,
                            MENSAJE_BIENVENIDA + estudiante.get().getNombre(),
                            estudiante.get());
                } else {
                    respuesta.setMensaje(MENSAJE_CREDENCIALES_INCORRECTAS);
                }
            }
        }

        return respuesta;
    }

    private boolean tieneTexto(String texto) {
        return texto != null && !texto.trim().isEmpty();
    }

    private boolean tieneAcceso(Personal personal) {
        return personal.getRol() == Rol.COORDINADORA
                || personal.getRol() == Rol.ADMINISTRATIVO;
    }
}