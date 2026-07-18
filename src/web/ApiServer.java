package web;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import control.G_ConsultarIndice;
import control.G_EliminarIndice;
import control.G_ModificarIndice;
import dao.IAuditoriaRepository;
import dao.IExpedienteRepository;
import entidad.E_Expediente;
import entidad.E_IndiceInvertido;
import entidad.E_RegistroAuditoria;
import servicio.ServiceConsultarIndice;
import servicio.ServiceCrearIndice;
import servicio.ServiceEliminarIndice;
import servicio.ServiceMantenerIndice;

import java.io.*;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Capa "web": es el punto de entrada entre la interfaz HTML (Presentación,
 * fuera de Java) y el resto del sistema (Control -> Servicio -> DAO ->
 * Entidad, todo en Java, sin cambios respecto a la versión de consola).
 *
 * No usa ningún framework (Spring, etc.) ni librerías externas: solo
 * com.sun.net.httpserver, incluido en el JDK estándar.
 */
public class ApiServer {

    private final G_ModificarIndice gModificar;
    private final G_ConsultarIndice gConsultar;
    private final G_EliminarIndice gEliminar;
    private final IExpedienteRepository daoExpediente;
    private final IAuditoriaRepository daoAuditoria;

    public ApiServer(G_ModificarIndice gModificar, G_ConsultarIndice gConsultar, G_EliminarIndice gEliminar,
                      IExpedienteRepository daoExpediente, IAuditoriaRepository daoAuditoria) {
        this.gModificar = gModificar;
        this.gConsultar = gConsultar;
        this.gEliminar = gEliminar;
        this.daoExpediente = daoExpediente;
        this.daoAuditoria = daoAuditoria;
    }

    public void iniciar(int puerto) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(puerto), 0);

        // --- Endpoints de las 4 operaciones CRUD ---
        server.createContext("/api/indice/crear", cors(this::crear));
        server.createContext("/api/indice/estado", cors(this::estado));
        server.createContext("/api/indice/actualizar", cors(this::actualizar));
        server.createContext("/api/indice/eliminar", cors(this::eliminar));
        server.createContext("/api/indice/eliminarRegistro", cors(this::eliminarRegistro));

        // --- Endpoints de apoyo, para que el HTML pueda mostrar contexto ---
        server.createContext("/api/expedientes", cors(this::listarExpedientes));
        server.createContext("/api/auditoria", cors(this::listarAuditoria));

        // --- Endpoints de interacción real desde el HTML (insertar/actualizar/buscar) ---
        server.createContext("/api/expedientes/agregar", cors(this::agregarExpediente));
        server.createContext("/api/expedientes/actualizar", cors(this::actualizarExpediente));
        server.createContext("/api/indice/buscar", cors(this::buscar));

        // --- Archivos estáticos del front-end (HTML/CSS/JS) ---
        server.createContext("/", this::archivosEstaticos);

        server.setExecutor(null);
        server.start();
        System.out.println("Servidor iniciado: http://localhost:" + puerto);
    }

    // ---------------------------------------------------------------
    // CREATE
    // ---------------------------------------------------------------
    private void crear(HttpExchange ex) throws IOException {
        Map<String, Object> resultado = gModificar.iniciarIndexacion();
        responderJson(ex, 200, resultado);
    }

    // ---------------------------------------------------------------
    // READ
    // ---------------------------------------------------------------
    private void estado(HttpExchange ex) throws IOException {
        Map<String, Object> resultado = gConsultar.consultarEstadoIndice();
        responderJson(ex, 200, resultado);
    }

    // ---------------------------------------------------------------
    // UPDATE
    // ---------------------------------------------------------------
    private void actualizar(HttpExchange ex) throws IOException {
        Map<String, Object> resultado = gModificar.actualizarIndice();
        responderJson(ex, 200, resultado);
    }

    // ---------------------------------------------------------------
    // DELETE
    // ---------------------------------------------------------------
    private void eliminar(HttpExchange ex) throws IOException {
        Map<String, String> params = leerParametros(ex);
        String criterio = params.getOrDefault("criterio", "");
        String motivo = params.getOrDefault("motivo", "");
        Map<String, Object> resultado = gEliminar.eliminar(criterio, motivo);
        responderJson(ex, 200, resultado);
    }

    // ---------------------------------------------------------------
    // DELETE (quirúrgico) — borrar un único registro ya localizado por idRegistro
    // ---------------------------------------------------------------
    private void eliminarRegistro(HttpExchange ex) throws IOException {
        Map<String, String> params = leerParametros(ex);
        String motivo = params.getOrDefault("motivo", "");
        int idRegistro;
        try {
            idRegistro = Integer.parseInt(params.getOrDefault("idRegistro", "").trim());
        } catch (NumberFormatException e) {
            responderJson(ex, 200, Map.of("exito", false, "mensaje", "Id de registro invalido."));
            return;
        }

        Map<String, Object> resultado = gEliminar.eliminarPorIdRegistro(idRegistro, motivo);
        responderJson(ex, 200, resultado);
    }

    // ---------------------------------------------------------------
    // CREATE (real) — insertar un expediente nuevo en el repositorio
    // ---------------------------------------------------------------
    private void agregarExpediente(HttpExchange ex) throws IOException {
        Map<String, String> params = leerParametros(ex);
        String nombre = params.getOrDefault("nombreArchivo", "").trim();
        String contenido = params.getOrDefault("contenido", "").trim();

        if (nombre.isEmpty() || contenido.isEmpty()) {
            responderJson(ex, 200, Map.of("exito", false, "mensaje", "Debes indicar nombre de archivo y contenido."));
            return;
        }

        E_Expediente nuevo = gModificar.agregarExpedientePrueba(nombre, contenido);
        responderJson(ex, 200, Map.of(
                "exito", true,
                "idExpediente", nuevo.getIdExpediente(),
                "mensaje", "Expediente insertado en el repositorio"
        ));
    }

    // ---------------------------------------------------------------
    // UPDATE (real) — editar el contenido de un expediente existente
    // ---------------------------------------------------------------
    private void actualizarExpediente(HttpExchange ex) throws IOException {
        Map<String, String> params = leerParametros(ex);
        String contenido = params.getOrDefault("contenido", "").trim();
        int idExpediente;
        try {
            idExpediente = Integer.parseInt(params.getOrDefault("idExpediente", "").trim());
        } catch (NumberFormatException e) {
            responderJson(ex, 200, Map.of("exito", false, "mensaje", "Id de expediente invalido."));
            return;
        }
        if (contenido.isEmpty()) {
            responderJson(ex, 200, Map.of("exito", false, "mensaje", "El contenido no puede estar vacio."));
            return;
        }

        Map<String, Object> resultado = gModificar.editarExpediente(idExpediente, contenido);
        responderJson(ex, 200, resultado);
    }

    // ---------------------------------------------------------------
    // READ (real) — buscar un término/id en el índice ya construido
    // ---------------------------------------------------------------
    private void buscar(HttpExchange ex) throws IOException {
        Map<String, String> params = leerParametros(ex);
        String criterio = params.getOrDefault("criterio", "").trim();

        if (criterio.isEmpty()) {
            responderJson(ex, 200, Map.of("exito", false, "mensaje", "Ingresa un criterio de busqueda."));
            return;
        }

        List<E_IndiceInvertido.Posting> encontrados = gConsultar.buscarRegistros(criterio);
        if (encontrados.isEmpty()) {
            responderJson(ex, 200, Map.of("exito", false, "mensaje", "No se encontraron registros para \"" + criterio + "\"."));
            return;
        }

        StringBuilder sb = new StringBuilder();
        sb.append("{\"exito\":true,\"registros\":[");
        for (int i = 0; i < encontrados.size(); i++) {
            E_IndiceInvertido.Posting p = encontrados.get(i);
            if (i > 0) sb.append(',');
            sb.append(JsonUtil.toJson(Map.of(
                    "idRegistro", p.getIdRegistro(),
                    "idExpediente", p.getIdExpediente(),
                    "termino", p.getTermino(),
                    "frecuencia", p.getFrecuenciaDocumental()
            )));
        }
        sb.append("]}");
        responderTexto(ex, 200, sb.toString(), "application/json");
    }

    // ---------------------------------------------------------------
    // Apoyo: listar expedientes (para que el HTML sepa qué hay cargado)
    // ---------------------------------------------------------------
    private void listarExpedientes(HttpExchange ex) throws IOException {
        List<E_Expediente> lista = daoExpediente.consultarExpedientes();
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < lista.size(); i++) {
            E_Expediente e = lista.get(i);
            if (i > 0) sb.append(',');
            sb.append(JsonUtil.toJson(Map.of(
                    "idExpediente", e.getIdExpediente(),
                    "nombreArchivo", e.getNombreArchivo(),
                    "fechaModificacion", e.getFechaModificacion().toString(),
                    "contenido", e.getContenidoSimulado()
            )));
        }
        sb.append(']');
        responderTexto(ex, 200, sb.toString(), "application/json");
    }

    private void listarAuditoria(HttpExchange ex) throws IOException {
        List<E_RegistroAuditoria> lista = daoAuditoria.listar();
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < lista.size(); i++) {
            E_RegistroAuditoria a = lista.get(i);
            if (i > 0) sb.append(',');
            sb.append(JsonUtil.toJson(Map.of(
                    "id", a.getIdAuditoria(),
                    "accion", a.getAccion(),
                    "motivo", a.getMotivo(),
                    "fecha", a.getFecha().toString(),
                    "datos", a.getDatosAfectados()
            )));
        }
        sb.append(']');
        responderTexto(ex, 200, sb.toString(), "application/json");
    }

    // ---------------------------------------------------------------
    // Archivos estáticos (webapp/index.html, style.css, script.js)
    // ---------------------------------------------------------------
    private void archivosEstaticos(HttpExchange ex) throws IOException {
        String ruta = ex.getRequestURI().getPath();
        if (ruta.equals("/")) ruta = "/index.html";

        Path archivo = Path.of("webapp" + ruta).normalize();
        if (!archivo.startsWith("webapp") || !Files.exists(archivo) || Files.isDirectory(archivo)) {
            responderTexto(ex, 404, "No encontrado: " + ruta, "text/plain");
            return;
        }

        String contentType = "text/plain";
        if (ruta.endsWith(".html")) contentType = "text/html; charset=utf-8";
        else if (ruta.endsWith(".css")) contentType = "text/css";
        else if (ruta.endsWith(".js")) contentType = "application/javascript";

        byte[] datos = Files.readAllBytes(archivo);
        ex.getResponseHeaders().set("Content-Type", contentType);
        ex.sendResponseHeaders(200, datos.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(datos);
        }
    }

    // ---------------------------------------------------------------
    // Utilitarios internos
    // ---------------------------------------------------------------

    /** Envuelve un handler agregando encabezados CORS (útil si el HTML se abre desde otro origen/puerto). */
    private HttpHandler cors(HttpHandler handler) {
        return ex -> {
            ex.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
            ex.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
            ex.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type");
            if ("OPTIONS".equalsIgnoreCase(ex.getRequestMethod())) {
                ex.sendResponseHeaders(204, -1);
                return;
            }
            try {
                handler.handle(ex);
            } catch (Exception e) {
                e.printStackTrace();
                Map<String, Object> error = Map.of("exito", false, "mensaje", "Error interno: " + e.getMessage());
                responderJson(ex, 500, error);
            }
        };
    }

    private Map<String, String> leerParametros(HttpExchange ex) throws IOException {
        String query = ex.getRequestURI().getQuery();
        if ("POST".equalsIgnoreCase(ex.getRequestMethod())) {
            String cuerpo = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            if (!cuerpo.isBlank()) return JsonUtil.parseParams(cuerpo);
        }
        return JsonUtil.parseParams(query);
    }

    private void responderJson(HttpExchange ex, int status, Map<String, Object> body) throws IOException {
        responderTexto(ex, status, JsonUtil.toJson(body), "application/json");
    }

    private void responderTexto(HttpExchange ex, int status, String texto, String contentType) throws IOException {
        byte[] datos = texto.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", contentType + "; charset=utf-8");
        ex.sendResponseHeaders(status, datos.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(datos);
        }
    }
}
