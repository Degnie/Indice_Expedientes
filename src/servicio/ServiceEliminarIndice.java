package servicio;

/** Servicio de negocio para la eliminación de registros del índice (Eliminar Índice). */
public class ServiceEliminarIndice {

    /**
     * Corresponde a "ServiceEliminarIndice -> ServiceEliminarIndice : validarMotivo()"
     * (auto-mensaje). Exige que el administrador justifique la eliminación.
     */
    public boolean validarMotivo(String motivo) {
        return motivo != null && motivo.trim().length() >= 5;
    }
}
