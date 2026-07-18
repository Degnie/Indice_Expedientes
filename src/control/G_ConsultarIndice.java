package control;

import dao.IExpedienteRepository;
import dao.IIndiceRepository;
import entidad.E_Expediente;
import entidad.E_IndiceInvertido;
import servicio.ServiceConsultarIndice;

import java.util.List;
import java.util.Map;

/** Controlador para "Consultar Estado del Índice". */
public class G_ConsultarIndice {

    private final IIndiceRepository daoIndice;
    private final IExpedienteRepository daoExpediente;
    private final ServiceConsultarIndice service;

    public G_ConsultarIndice(IIndiceRepository daoIndice, IExpedienteRepository daoExpediente, ServiceConsultarIndice service) {
        this.daoIndice = daoIndice;
        this.daoExpediente = daoExpediente;
        this.service = service;
    }

    /** Corresponde a "IU_ConsultarIndice -> G_ConsultarIndice : consultarEstadoIndice()". */
    public Map<String, Object> consultarEstadoIndice() {
        E_IndiceInvertido indice = daoIndice.selectIndice();
        return service.extrarEstadisticas(indice);
    }

    /**
     * Adición para la interfaz visual: expone el detalle de registros del índice
     * (no existía en el diagrama original, que solo pedía estadísticas agregadas).
     * No modifica el comportamiento de consultarEstadoIndice(); es un método nuevo.
     */
    public List<E_IndiceInvertido.Posting> obtenerRegistros() {
        E_IndiceInvertido indice = daoIndice.selectIndice();
        if (indice == null) return List.of();
        return indice.getIndice().values().stream()
                .flatMap(List::stream)
                .toList();
    }

    /**
     * Adición para la interfaz visual: búsqueda real de un término (o id de
     * expediente/registro) dentro del índice ya construido, reutilizando
     * E_IndiceInvertido.buscar(criterio). Si no hay coincidencias en el índice
     * (que solo tokeniza el contenido, no el nombre de archivo), se intenta
     * resolver el criterio como nombre de archivo de expediente y se listan
     * los postings de ese expediente.
     */
    public List<E_IndiceInvertido.Posting> buscarRegistros(String criterio) {
        E_IndiceInvertido indice = daoIndice.selectIndice();
        if (indice == null) return List.of();

        List<E_IndiceInvertido.Posting> resultado = indice.buscar(criterio);
        if (!resultado.isEmpty()) return resultado;

        E_Expediente expediente = daoExpediente.buscarPorNombre(criterio);
        if (expediente == null) return List.of();
        return indice.buscar(String.valueOf(expediente.getIdExpediente()));
    }
}
