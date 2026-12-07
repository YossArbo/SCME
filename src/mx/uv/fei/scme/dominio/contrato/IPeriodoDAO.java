/*
 * Autor: Miguel Ángel Aguilar Carrillo
 * Fecha de creación: 07/12/2026
 * Fecha de modificación: 07/12/2026
 * Descripción: Operaciones de acceso a datos de los periodos escolares.
 */

package mx.uv.fei.scme.dominio.contrato;

import java.util.List;
import mx.uv.fei.scme.dominio.pojo.Periodo;
import mx.uv.fei.scme.excepciones.DAOException;

public interface IPeriodoDAO {

    /**
     * Obtiene los periodos escolares ordenados del más reciente al más antiguo.
     *
     * @return lista de periodos disponibles o una lista vacía
     * @throws DAOException si no es posible consultar la base de datos
     */
    List<Periodo> obtenerPeriodos() throws DAOException;
}
