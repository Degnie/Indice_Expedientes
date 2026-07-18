package entidad;

import java.time.LocalDateTime;

/**
 * Entidad de dominio: un registro de auditoría, generado cuando se elimina
 * (o modifica de forma sensible) el índice, para trazabilidad.
 * Corresponde al mensaje "newAuditoria(motivo, fecha, datos)" del diagrama
 * de diseño de Eliminar Índice.
 */
public class E_RegistroAuditoria {

    private static int contador = 1;

    private final int idAuditoria;
    private final String accion;
    private final String motivo;
    private final LocalDateTime fecha;
    private final String datosAfectados;

    public E_RegistroAuditoria(String accion, String motivo, LocalDateTime fecha, String datosAfectados) {
        this.idAuditoria = contador++;
        this.accion = accion;
        this.motivo = motivo;
        this.fecha = fecha;
        this.datosAfectados = datosAfectados;
    }

    private E_RegistroAuditoria(int idAuditoria, String accion, String motivo, LocalDateTime fecha, String datosAfectados) {
        this.idAuditoria = idAuditoria;
        this.accion = accion;
        this.motivo = motivo;
        this.fecha = fecha;
        this.datosAfectados = datosAfectados;
    }

    /**
     * Reconstruye un registro ya persistido con su id real (usado por
     * implementaciones JDBC de IAuditoriaRepository, donde el id lo asigna
     * la secuencia de la base de datos, no el contador en memoria).
     */
    public static E_RegistroAuditoria reconstruir(int idAuditoria, String accion, String motivo,
                                                   LocalDateTime fecha, String datosAfectados) {
        return new E_RegistroAuditoria(idAuditoria, accion, motivo, fecha, datosAfectados);
    }

    public int getIdAuditoria() { return idAuditoria; }
    public String getAccion() { return accion; }
    public String getMotivo() { return motivo; }
    public LocalDateTime getFecha() { return fecha; }
    public String getDatosAfectados() { return datosAfectados; }

    @Override
    public String toString() {
        return "Auditoria{id=" + idAuditoria + ", accion='" + accion + "', motivo='" + motivo
                + "', fecha=" + fecha + ", datos='" + datosAfectados + "'}";
    }
}
