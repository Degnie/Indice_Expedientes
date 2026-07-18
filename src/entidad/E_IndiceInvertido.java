package entidad;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Entidad de dominio: el índice invertido completo.
 * Internamente es un mapa término -> lista de postings (E_IndiceInvertido.Posting),
 * cada uno equivalente a una fila de la tabla Registro_Indice del modelo de dominio
 * (idRegistro, idExpediente, idTermino, frecuenciaDocumental).
 */
public class E_IndiceInvertido {

    /** Una entrada individual del índice invertido (un "posting"). */
    public static class Posting {
        private final int idRegistro;
        private final int idExpediente;
        private final String termino;
        private int frecuenciaDocumental;

        public Posting(int idRegistro, int idExpediente, String termino, int frecuenciaDocumental) {
            this.idRegistro = idRegistro;
            this.idExpediente = idExpediente;
            this.termino = termino;
            this.frecuenciaDocumental = frecuenciaDocumental;
        }

        public int getIdRegistro() { return idRegistro; }
        public int getIdExpediente() { return idExpediente; }
        public String getTermino() { return termino; }
        public int getFrecuenciaDocumental() { return frecuenciaDocumental; }
        public void incrementarFrecuencia(int n) { this.frecuenciaDocumental += n; }

        @Override
        public String toString() {
            return "Registro{idRegistro=" + idRegistro + ", idExpediente=" + idExpediente
                    + ", termino='" + termino + "', frecuencia=" + frecuenciaDocumental + "}";
        }
    }

    // ConcurrentHashMap + CopyOnWriteArrayList: el índice se lee mucho más de lo que se escribe
    // (búsquedas desde el HTML) y puede recibir crear/actualizar/eliminar concurrentes.
    private final Map<String, List<Posting>> mapaInvertido = new ConcurrentHashMap<>();
    private LocalDateTime fechaCreacion;
    private static int contadorIdRegistro = 1;

    /**
     * Corresponde al mensaje "new(Map<docId, tokens>)" de los diagramas de Crear
     * y Actualizar Índice: construye el índice invertido a partir de los tokens
     * generados por el Servicio de normalización.
     */
    public E_IndiceInvertido(Map<Integer, List<String>> docIdTokens) {
        this.fechaCreacion = LocalDateTime.now();
        for (Map.Entry<Integer, List<String>> entry : docIdTokens.entrySet()) {
            int idExpediente = entry.getKey();
            Map<String, Integer> frecuenciasPorTermino = new HashMap<>();
            for (String token : entry.getValue()) {
                frecuenciasPorTermino.merge(token, 1, Integer::sum);
            }
            for (Map.Entry<String, Integer> fe : frecuenciasPorTermino.entrySet()) {
                Posting p = new Posting(contadorIdRegistro++, idExpediente, fe.getKey(), fe.getValue());
                mapaInvertido.computeIfAbsent(fe.getKey(), k -> new CopyOnWriteArrayList<>()).add(p);
            }
        }
    }

    /** Corresponde a "G_ConsultarIndice -> E_IndiceInvertido : getIndice". */
    public Map<String, List<Posting>> getIndice() {
        return mapaInvertido;
    }

    /**
     * Reconstruye un índice en memoria a partir de postings ya persistidos.
     * Usado por las implementaciones JDBC de IIndiceRepository (Oracle), donde
     * la tabla es la fuente de verdad y este objeto es solo una vista temporal
     * para que Control/Servicio operen igual que con la versión en memoria.
     */
    public static E_IndiceInvertido desdePostings(List<Posting> postings, LocalDateTime fechaCreacion) {
        E_IndiceInvertido indice = new E_IndiceInvertido(Map.of());
        for (Posting p : postings) {
            indice.mapaInvertido.computeIfAbsent(p.getTermino(), k -> new CopyOnWriteArrayList<>()).add(p);
        }
        indice.fechaCreacion = fechaCreacion;
        return indice;
    }

    public LocalDateTime getFechaCreacion() { return fechaCreacion; }

    /**
     * Corresponde a "G_ModificarIndice -> E_IndiceInvertido : new(...)" seguido de
     * "merge(nuevoIndice)" en Actualizar Índice: fusiona un índice parcial (recién
     * construido a partir de expedientes nuevos) dentro de este índice existente.
     */
    public void merge(E_IndiceInvertido otro) {
        for (Map.Entry<String, List<Posting>> entry : otro.mapaInvertido.entrySet()) {
            mapaInvertido.computeIfAbsent(entry.getKey(), k -> new CopyOnWriteArrayList<>()).addAll(entry.getValue());
        }
        this.fechaCreacion = LocalDateTime.now();
    }

    /**
     * Corresponde a "G_EliminarIndice -> E_IndiceInvertido : borrarIndice()":
     * elimina del índice todos los postings cuyo término o expediente coincidan
     * con el criterio (marcado lógico antes del borrado físico en el DAO).
     */
    public int borrarIndice(String criterio) {
        // CopyOnWriteArrayList no soporta Iterator.remove(); removeIf() sí (reemplaza
        // el arreglo interno completo), por eso se cuenta con un contador aparte.
        int[] eliminados = {0};
        for (List<Posting> postings : mapaInvertido.values()) {
            postings.removeIf(p -> {
                boolean coincide = p.getTermino().equalsIgnoreCase(criterio)
                        || String.valueOf(p.getIdExpediente()).equals(criterio)
                        || String.valueOf(p.getIdRegistro()).equals(criterio);
                if (coincide) eliminados[0]++;
                return coincide;
            });
        }
        return eliminados[0];
    }

    /**
     * Elimina del índice todos los postings de un expediente específico (usado
     * al reindexar un expediente editado, para no dejar entradas duplicadas
     * con el contenido anterior).
     */
    public int eliminarPorExpediente(int idExpediente) {
        int[] eliminados = {0};
        for (List<Posting> postings : mapaInvertido.values()) {
            postings.removeIf(p -> {
                boolean coincide = p.getIdExpediente() == idExpediente;
                if (coincide) eliminados[0]++;
                return coincide;
            });
        }
        return eliminados[0];
    }

    /**
     * Búsqueda por término, idExpediente o idRegistro (usada en Consultar y Eliminar).
     * Caso común (término): acceso directo O(1) por llave del mapa, en vez del
     * escaneo O(V*P) anterior. Solo si el criterio es numérico (búsqueda por id)
     * se recurre a un escaneo, ya que los ids no son la llave del índice invertido.
     */
    public List<Posting> buscar(String criterio) {
        List<Posting> directo = mapaInvertido.get(criterio.toLowerCase());
        if (directo != null) {
            return new ArrayList<>(directo);
        }

        List<Posting> resultado = new ArrayList<>();
        try {
            Integer.parseInt(criterio);
        } catch (NumberFormatException e) {
            return resultado; // no es término exacto ni id numérico
        }
        for (List<Posting> postings : mapaInvertido.values()) {
            for (Posting p : postings) {
                if (String.valueOf(p.getIdExpediente()).equals(criterio)
                        || String.valueOf(p.getIdRegistro()).equals(criterio)) {
                    resultado.add(p);
                }
            }
        }
        return resultado;
    }

    /**
     * Elimina exactamente un posting por su idRegistro único (borrado quirúrgico,
     * a diferencia de borrarIndice(criterio) que puede coincidir en cascada con
     * un término o idExpediente compartido por varios registros).
     */
    public Posting eliminarPorIdRegistro(int idRegistro) {
        for (List<Posting> postings : mapaInvertido.values()) {
            for (Posting p : postings) {
                if (p.getIdRegistro() == idRegistro) {
                    postings.remove(p);
                    return p;
                }
            }
        }
        return null;
    }

    public int totalRegistros() {
        return mapaInvertido.values().stream().mapToInt(List::size).sum();
    }

    public int totalTerminos() {
        return mapaInvertido.size();
    }
}
