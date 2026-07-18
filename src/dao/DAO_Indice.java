package dao;

import entidad.E_IndiceInvertido;
import java.time.LocalDateTime;

/**
 * DAO en memoria para el índice invertido. Mantiene el índice "persistido"
 * como un único objeto en memoria (en vez de un archivo binario en disco,
 * como describe el RF-01 del ERS).
 */
public class DAO_Indice implements IIndiceRepository {

    private volatile E_IndiceInvertido indiceActual;
    private volatile LocalDateTime fechaUltimaIndexacion;

    /**
     * Corresponde a "G_ModificarIndice -> DAO_Indice : new(Map<docId, tokens>)" seguido
     * de la persistencia del índice recién creado.
     * NOTA: en el diagrama original (R_CrearIndice) el mensaje "insert(nuevoIndice)"
     * apunta a DAO_Expediente, lo cual es casi con certeza un desliz de modelado
     * (no correspondería que el DAO de expedientes persista el índice). Aquí se
     * implementa en el lugar que tiene sentido funcional: DAO_Indice.
     */
    public synchronized void insertarIndiceCompleto(E_IndiceInvertido nuevoIndice) {
        this.indiceActual = nuevoIndice;
        this.fechaUltimaIndexacion = LocalDateTime.now();
    }

    /** Corresponde a "G_ConsultarIndice -> DAO_Indice : selectIndice()". */
    public E_IndiceInvertido selectIndice() {
        return indiceActual;
    }

    /** Corresponde a "G_ModificarIndice -> DAO_Indice : consultaUltimaFechaIndexada()". */
    public LocalDateTime consultaUltimaFechaIndexada() {
        return fechaUltimaIndexacion;
    }

    /** Corresponde a "G_ModificarIndice -> DAO_Indice : merge(nuevoIndice)". */
    public synchronized void merge(E_IndiceInvertido indiceParcial) {
        if (indiceActual == null) {
            this.indiceActual = indiceParcial;
        } else {
            indiceActual.merge(indiceParcial);
        }
        this.fechaUltimaIndexacion = LocalDateTime.now();
    }

    /** Corresponde a "G_EliminarIndice -> DAO_Indice : consultarIndice()". */
    public E_IndiceInvertido consultarIndice() {
        return indiceActual;
    }

    /** Corresponde a "G_EliminarIndice -> DAO_Indice : deleteIndice()". */
    public synchronized int deleteIndice(String criterio) {
        if (indiceActual == null) return 0;
        return indiceActual.borrarIndice(criterio);
    }

    /** Borrado quirúrgico de un único posting por idRegistro (ver E_IndiceInvertido.eliminarPorIdRegistro). */
    public synchronized E_IndiceInvertido.Posting deleteIndicePorIdRegistro(int idRegistro) {
        if (indiceActual == null) return null;
        return indiceActual.eliminarPorIdRegistro(idRegistro);
    }

    public boolean existeIndice() {
        return indiceActual != null;
    }

    /** Elimina del índice actual todos los postings de un expediente (para reindexarlo tras editarlo). */
    public synchronized int eliminarPorExpediente(int idExpediente) {
        if (indiceActual == null) return 0;
        return indiceActual.eliminarPorExpediente(idExpediente);
    }
}
