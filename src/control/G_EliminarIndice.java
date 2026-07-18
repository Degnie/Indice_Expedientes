package control;

import dao.IAuditoriaRepository;
import dao.IIndiceRepository;
import entidad.E_IndiceInvertido;
import entidad.E_RegistroAuditoria;
import servicio.ServiceEliminarIndice;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/** Controlador para "Eliminar Registro de Índice". */
public class G_EliminarIndice {

    private final IIndiceRepository daoIndice;
    private final IAuditoriaRepository daoAuditoria;
    private final ServiceEliminarIndice service;

    public G_EliminarIndice(IIndiceRepository daoIndice, IAuditoriaRepository daoAuditoria, ServiceEliminarIndice service) {
        this.daoIndice = daoIndice;
        this.daoAuditoria = daoAuditoria;
        this.service = service;
    }

    /** Corresponde a "IU_EliminarIndice -> G_EliminarIndice : eliminar(motivo)". */
    public Map<String, Object> eliminar(String criterio, String motivo) {
        if (!service.validarMotivo(motivo)) {
            return Map.of("exito", false, "mensaje", "Motivo inválido: debe tener al menos 5 caracteres.");
        }

        E_IndiceInvertido indice = daoIndice.consultarIndice();
        if (indice == null) {
            return Map.of("exito", false, "mensaje", "No existe un índice construido.");
        }
        List<E_IndiceInvertido.Posting> encontrados = indice.buscar(criterio);
        if (encontrados.isEmpty()) {
            return Map.of("exito", false, "mensaje", "No se encontraron registros para el criterio: " + criterio);
        }

        int eliminados = daoIndice.deleteIndice(criterio);

        String detalle = encontrados.stream()
                .map(p -> "idRegistro=" + p.getIdRegistro() + "/idExpediente=" + p.getIdExpediente())
                .collect(java.util.stream.Collectors.joining(", "));
        E_RegistroAuditoria auditoria = new E_RegistroAuditoria(
                "ELIMINAR_REGISTRO_INDICE", motivo, LocalDateTime.now(),
                eliminados + " registro(s) eliminado(s) para criterio '" + criterio + "': " + detalle);
        daoAuditoria.insertAuditoria(auditoria);

        return Map.of(
                "exito", true,
                "registrosEliminados", eliminados,
                "idAuditoria", auditoria.getIdAuditoria(),
                "mensaje", "Borrado con exito"
        );
    }

    /**
     * Adición para la interfaz visual: borrado quirúrgico de un único registro
     * ya localizado por búsqueda previa (por idRegistro), en vez del borrado en
     * cascada por criterio abierto de eliminar(criterio, motivo).
     */
    public Map<String, Object> eliminarPorIdRegistro(int idRegistro, String motivo) {
        if (!service.validarMotivo(motivo)) {
            return Map.of("exito", false, "mensaje", "Motivo inválido: debe tener al menos 5 caracteres.");
        }

        E_IndiceInvertido.Posting eliminado = daoIndice.deleteIndicePorIdRegistro(idRegistro);
        if (eliminado == null) {
            return Map.of("exito", false, "mensaje", "No existe un registro con id " + idRegistro);
        }

        E_RegistroAuditoria auditoria = new E_RegistroAuditoria(
                "ELIMINAR_REGISTRO_INDICE", motivo, LocalDateTime.now(),
                "idRegistro=" + eliminado.getIdRegistro() + "/idExpediente=" + eliminado.getIdExpediente()
                        + "/termino='" + eliminado.getTermino() + "'");
        daoAuditoria.insertAuditoria(auditoria);

        return Map.of(
                "exito", true,
                "registrosEliminados", 1,
                "idAuditoria", auditoria.getIdAuditoria(),
                "mensaje", "Borrado con exito"
        );
    }
}
