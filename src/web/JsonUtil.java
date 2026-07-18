package web;

import java.time.temporal.Temporal;
import java.util.List;
import java.util.Map;

/**
 * Utilitario mínimo para convertir Map/List/valores simples a texto JSON.
 * No se usa ninguna librería externa (Gson/Jackson) porque este entorno no
 * tiene acceso a Maven Central; con las estructuras simples que maneja este
 * proyecto (Map<String,Object>, List, String, número, boolean, fecha) esto
 * es suficiente y evita depender de un .jar externo para compilar.
 */
public final class JsonUtil {

    private JsonUtil() {}

    public static String toJson(Object valor) {
        StringBuilder sb = new StringBuilder();
        escribir(valor, sb);
        return sb.toString();
    }

    @SuppressWarnings("unchecked")
    private static void escribir(Object valor, StringBuilder sb) {
        if (valor == null) {
            sb.append("null");
        } else if (valor instanceof Map) {
            sb.append('{');
            boolean primero = true;
            for (Map.Entry<Object, Object> e : ((Map<Object, Object>) valor).entrySet()) {
                if (!primero) sb.append(',');
                primero = false;
                escribirString(String.valueOf(e.getKey()), sb);
                sb.append(':');
                escribir(e.getValue(), sb);
            }
            sb.append('}');
        } else if (valor instanceof List) {
            sb.append('[');
            boolean primero = true;
            for (Object item : (List<Object>) valor) {
                if (!primero) sb.append(',');
                primero = false;
                escribir(item, sb);
            }
            sb.append(']');
        } else if (valor instanceof Number || valor instanceof Boolean) {
            sb.append(valor.toString());
        } else if (valor instanceof Temporal) {
            escribirString(valor.toString(), sb);
        } else {
            escribirString(valor.toString(), sb);
        }
    }

    private static void escribirString(String s, StringBuilder sb) {
        sb.append('"');
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '"': sb.append("\\\""); break;
                case '\\': sb.append("\\\\"); break;
                case '\n': sb.append("\\n"); break;
                case '\r': sb.append("\\r"); break;
                case '\t': sb.append("\\t"); break;
                default:
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
            }
        }
        sb.append('"');
    }

    /** Parser mínimo para leer parámetros simples tipo "clave=valor&clave2=valor2" (form-urlencoded o querystring). */
    public static Map<String, String> parseParams(String cuerpo) {
        Map<String, String> params = new java.util.LinkedHashMap<>();
        if (cuerpo == null || cuerpo.isBlank()) return params;
        for (String par : cuerpo.split("&")) {
            String[] kv = par.split("=", 2);
            String k = java.net.URLDecoder.decode(kv[0], java.nio.charset.StandardCharsets.UTF_8);
            String v = kv.length > 1 ? java.net.URLDecoder.decode(kv[1], java.nio.charset.StandardCharsets.UTF_8) : "";
            params.put(k, v);
        }
        return params;
    }
}
