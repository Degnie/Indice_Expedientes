package dao;

import entidad.E_Expediente;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Contrato de persistencia de expedientes. DAO_Expediente es la implementación
 * en memoria; una futura OracleExpedienteRepositoryImpl (JDBC) implementará
 * este mismo contrato sin que Control tenga que cambiar.
 */
public interface IExpedienteRepository {
    List<E_Expediente> consultarExpedientes();
    List<E_Expediente> consultarExpedientesNuevos(LocalDateTime fecha);
    E_Expediente agregarExpediente(String nombreArchivo, String ruta, LocalDateTime fecha, String contenido);
    E_Expediente buscarPorId(int idExpediente);
    E_Expediente buscarPorNombre(String textoBusqueda);
    boolean actualizarContenido(int idExpediente, String nuevoContenido);
}
