package util;

import java.util.*;

/**
 * Utilitario interno de lectura/normalización de texto, compartido por
 * ServiceCrearIndice y ServiceMantenerIndice (ambos exponen leerArchivo()
 * y normalizarTexto() en el diagrama de diseño; aquí delegan en esta misma
 * lógica para no duplicar código).
 */
public final class NormalizadorUtil {

    private static final Set<String> STOPWORDS = Set.of(
            "de", "la", "el", "en", "y", "a", "los", "las", "un", "una", "por", "con"
    );

    private NormalizadorUtil() {}

    /** Simula la lectura de un archivo desde disco (aquí, el contenido ya viene en memoria). */
    public static String leerArchivo(String contenidoSimulado) {
        return contenidoSimulado == null ? "" : contenidoSimulado;
    }

    /** Normaliza texto bruto: minúsculas, quita puntuación, tokeniza y filtra stopwords. */
    public static List<String> normalizarTexto(String textoBruto) {
        if (textoBruto == null || textoBruto.isBlank()) return List.of();
        String limpio = textoBruto.toLowerCase().replaceAll("[^a-záéíóúñ0-9\\s]", " ");
        List<String> tokens = new ArrayList<>();
        for (String tok : limpio.split("\\s+")) {
            if (!tok.isBlank() && !STOPWORDS.contains(tok)) {
                tokens.add(tok);
            }
        }
        return tokens;
    }
}
