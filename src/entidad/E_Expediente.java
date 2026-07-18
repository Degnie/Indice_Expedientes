package entidad;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Entidad de dominio: un expediente judicial del repositorio.
 * En este proyecto en memoria, el "contenido" simula el texto ya extraído
 * del archivo (PDF/DOCX/etc.), reemplazando la lectura real de disco.
 */
public class E_Expediente {

    private final int idExpediente;
    private final String nombreArchivo;
    private final String rutaAlmacenamiento;
    private LocalDateTime fechaModificacion;
    private String contenidoSimulado;

    public E_Expediente(int idExpediente, String nombreArchivo, String rutaAlmacenamiento,
                         LocalDateTime fechaModificacion, String contenidoSimulado) {
        this.idExpediente = idExpediente;
        this.nombreArchivo = nombreArchivo;
        this.rutaAlmacenamiento = rutaAlmacenamiento;
        this.fechaModificacion = fechaModificacion;
        this.contenidoSimulado = contenidoSimulado;
    }

    public int getIdExpediente() { return idExpediente; }
    public String getNombreArchivo() { return nombreArchivo; }
    public String getRutaAlmacenamiento() { return rutaAlmacenamiento; }
    public LocalDateTime getFechaModificacion() { return fechaModificacion; }
    public void setFechaModificacion(LocalDateTime f) { this.fechaModificacion = f; }
    public String getContenidoSimulado() { return contenidoSimulado; }
    public void setContenidoSimulado(String c) { this.contenidoSimulado = c; }

    /**
     * Corresponde al mensaje "G_ModificarIndice -> E_Expediente : getTotalExpedientes()"
     * del diagrama de secuencia de diseño de Crear Índice.
     */
    public static int getTotalExpedientes(List<E_Expediente> expedientes) {
        return expedientes.size();
    }

    /**
     * Corresponde al mensaje "G_ModificarIndice -> E_Expediente : getExpedientes(fecha)"
     * del diagrama de Actualizar Índice.
     */
    public static List<E_Expediente> getExpedientes(List<E_Expediente> todos, LocalDateTime desde) {
        return todos.stream()
                .filter(e -> e.getFechaModificacion().isAfter(desde))
                .toList();
    }

    @Override
    public String toString() {
        return "Expediente{id=" + idExpediente + ", archivo='" + nombreArchivo
                + "', modificado=" + fechaModificacion + "}";
    }
}
