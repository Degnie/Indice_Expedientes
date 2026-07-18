package control;

import dao.IExpedienteRepository;
import dao.IIndiceRepository;
import entidad.E_Expediente;
import entidad.E_IndiceInvertido;
import servicio.ServiceCrearIndice;
import servicio.ServiceMantenerIndice;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Controlador compartido entre "Generar Índice" y "Actualizar Índice",
 * tal como está modelado en el .mdl del proyecto (ambos casos de uso
 * reutilizan la misma clase de control G_ModificarIndice).
 */
public class G_ModificarIndice {

    private final IExpedienteRepository daoExpediente;
    private final IIndiceRepository daoIndice;
    private final ServiceCrearIndice serviceCrear;
    private final ServiceMantenerIndice serviceMantener;

    public G_ModificarIndice(IExpedienteRepository daoExpediente, IIndiceRepository daoIndice,
                              ServiceCrearIndice serviceCrear, ServiceMantenerIndice serviceMantener) {
        this.daoExpediente = daoExpediente;
        this.daoIndice = daoIndice;
        this.serviceCrear = serviceCrear;
        this.serviceMantener = serviceMantener;
    }

    /**
     * Corresponde a "IU_CrearIndice -> G_ModificarIndice : inciarIndexacion()".
     * Flujo completo de R_CrearIndice: consulta expedientes, indexa, construye
     * el índice y lo persiste.
     */
    public Map<String, Object> iniciarIndexacion() {
        List<E_Expediente> expedientes = daoExpediente.consultarExpedientes();
        int total = E_Expediente.getTotalExpedientes(expedientes);

        Map<Integer, List<String>> docIdTokens = serviceCrear.indexarArchivos(expedientes);
        E_IndiceInvertido nuevoIndice = new E_IndiceInvertido(docIdTokens);

        // Ver nota en DAO_Indice sobre el mensaje "insert(nuevoIndice)" del diagrama original.
        daoIndice.insertarIndiceCompleto(nuevoIndice);

        return Map.of(
                "expedientesIndexados", total,
                "totalRegistros", nuevoIndice.totalRegistros(),
                "totalTerminos", nuevoIndice.totalTerminos(),
                "mensaje", "Indexacion exitosa"
        );
    }

    /**
     * Corresponde a "IU_ModificarIndice -> G_ModificarIndice : consultarUltimoIndice()".
     * Flujo completo de R_ModificarIndice: reindexación incremental.
     */
    public Map<String, Object> actualizarIndice() {
        LocalDateTime ultimaFecha = daoIndice.consultaUltimaFechaIndexada();
        if (ultimaFecha == null) {
            return Map.of("mensaje", "No existe un índice previo; ejecute primero Generar Índice.");
        }

        List<E_Expediente> nuevos = daoExpediente.consultarExpedientesNuevos(ultimaFecha);
        if (nuevos.isEmpty()) {
            return Map.of("mensaje", "No hay expedientes nuevos desde la última indexación.",
                    "expedientesNuevos", 0);
        }

        Map<Integer, List<String>> docIdTokens = serviceMantener.indexarArchivos(nuevos);
        E_IndiceInvertido indiceParcial = new E_IndiceInvertido(docIdTokens);

        daoIndice.merge(indiceParcial);

        return Map.of(
                "expedientesNuevos", nuevos.size(),
                "mensaje", "reindexacion exitosa"
        );
    }

    /**
     * Adición para la interfaz visual: permite simular la llegada de un expediente
     * nuevo desde el panel de "Actualizar Índice", sin exponer DAO_Expediente
     * directamente a la capa de Presentación (se mantiene el paso por Control).
     */
    public E_Expediente agregarExpedientePrueba(String nombreArchivo, String contenido) {
        return daoExpediente.agregarExpediente(
                nombreArchivo, "/repo/prueba/" + nombreArchivo,
                LocalDateTime.now().plusSeconds(1), contenido);
    }

    /**
     * Adición para la interfaz visual: permite editar el contenido de un
     * expediente ya existente (operación UPDATE real sobre un registro).
     * Si ya existe un índice construido, retira sus postings anteriores y
     * lo reindexa de inmediato con el nuevo contenido; si aún no hay índice,
     * solo actualiza el expediente en el repositorio.
     */
    public Map<String, Object> editarExpediente(int idExpediente, String nuevoContenido) {
        E_Expediente existente = daoExpediente.buscarPorId(idExpediente);
        if (existente == null) {
            return Map.of("exito", false, "mensaje", "No existe un expediente con id " + idExpediente);
        }

        daoExpediente.actualizarContenido(idExpediente, nuevoContenido);

        if (!daoIndice.existeIndice()) {
            return Map.of(
                    "exito", true,
                    "idExpediente", idExpediente,
                    "mensaje", "Expediente actualizado. Aun no existe un indice; ejecute Generar Indice."
            );
        }

        daoIndice.eliminarPorExpediente(idExpediente);

        E_Expediente actualizado = daoExpediente.buscarPorId(idExpediente);
        Map<Integer, List<String>> docIdTokens = serviceMantener.indexarArchivos(List.of(actualizado));
        E_IndiceInvertido parcial = new E_IndiceInvertido(docIdTokens);
        daoIndice.merge(parcial);

        return Map.of(
                "exito", true,
                "idExpediente", idExpediente,
                "mensaje", "Expediente actualizado y reindexado"
        );
    }
}
