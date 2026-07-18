package servicio;

import entidad.E_IndiceInvertido;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/** Servicio de negocio para consultar estadísticas del índice (Consultar Índice). */
public class ServiceConsultarIndice {

    /** Corresponde a "G_ConsultarIndice -> ServiceConsultarIndice : extrarEstadisticas(Indice)". */
    public Map<String, Object> extrarEstadisticas(E_IndiceInvertido indice) {
        Map<String, Object> estadisticas = new LinkedHashMap<>();
        if (indice == null) {
            estadisticas.put("existeIndice", false);
            return estadisticas;
        }
        estadisticas.put("existeIndice", true);
        estadisticas.put("totalTerminos", indice.totalTerminos());
        estadisticas.put("totalRegistros", indice.totalRegistros());
        LocalDateTime fecha = indice.getFechaCreacion();
        estadisticas.put("fechaUltimaActualizacion", fecha);
        return estadisticas;
    }
}
