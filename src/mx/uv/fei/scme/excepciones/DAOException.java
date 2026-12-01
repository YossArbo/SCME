/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
/*
 * Autor: Heli Yosseline Arroyo Bonilla
 * Fecha de creación: 29/11/2026
 * Fecha de modificación: 30/11/2026
 * Descripción: Excepción que lanza la capa de acceso a datos para no exponer
 *              SQLException a las demás capas.
 */

package mx.uv.fei.scme.excepciones;

public class DAOException extends Exception {

    //private static final long serialVersionUID = 1L;

    public DAOException(String mensaje) {
        super(mensaje);
    }

    public DAOException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}