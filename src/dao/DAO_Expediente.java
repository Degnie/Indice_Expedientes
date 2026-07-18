package dao;

import entidad.E_Expediente;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * DAO en memoria para expedientes. Sustituye a una tabla real de base de datos
 * por una lista Java, precargada con datos de ejemplo para poder compilar y
 * probar todo el flujo sin necesitar un motor de BD.
 */
public class DAO_Expediente implements IExpedienteRepository {

    private final List<E_Expediente> expedientes = new CopyOnWriteArrayList<>();

    public DAO_Expediente() {
        // Datos semilla (simulan expedientes ya existentes en el repositorio)
        expedientes.add(new E_Expediente(1, "exp-2024-0001.pdf", "/repo/2024/0001",
                LocalDateTime.of(2024, 3, 10, 9, 0), "sentencia condenatoria homicidio culposo apelacion"));
        expedientes.add(new E_Expediente(2, "exp-2024-0002.pdf", "/repo/2024/0002",
                LocalDateTime.of(2024, 5, 22, 9, 0), "demanda civil incumplimiento contrato arrendamiento"));
        expedientes.add(new E_Expediente(3, "exp-2024-0003.pdf", "/repo/2024/0003",
                LocalDateTime.of(2024, 7, 2, 9, 0), "recurso apelacion sentencia absolutoria robo agravado"));
        expedientes.add(new E_Expediente(4, "exp-2024-0004.pdf", "/repo/2024/0004",
                LocalDateTime.of(2024, 1, 15, 9, 0), "demanda laboral despido arbitrario indemnizacion"));
        expedientes.add(new E_Expediente(5, "exp-2024-0005.pdf", "/repo/2024/0005",
                LocalDateTime.of(2024, 2, 20, 9, 0), "sentencia divorcio pension alimenticia custodia menor"));
        expedientes.add(new E_Expediente(6, "exp-2024-0006.pdf", "/repo/2024/0006",
                LocalDateTime.of(2024, 3, 5, 9, 0), "recurso casacion estafa agravada perjuicio economico"));
        expedientes.add(new E_Expediente(7, "exp-2024-0007.pdf", "/repo/2024/0007",
                LocalDateTime.of(2024, 3, 28, 9, 0), "demanda civil desalojo incumplimiento arrendamiento"));
        expedientes.add(new E_Expediente(8, "exp-2024-0008.pdf", "/repo/2024/0008",
                LocalDateTime.of(2024, 4, 12, 9, 0), "sentencia condenatoria lesiones culposas transito"));
        expedientes.add(new E_Expediente(9, "exp-2024-0009.pdf", "/repo/2024/0009",
                LocalDateTime.of(2024, 4, 30, 9, 0), "recurso apelacion medida cautelar embargo bienes"));
        expedientes.add(new E_Expediente(10, "exp-2024-0010.pdf", "/repo/2024/0010",
                LocalDateTime.of(2024, 5, 18, 9, 0), "demanda alimentos filiacion reconocimiento paternidad"));
        expedientes.add(new E_Expediente(11, "exp-2024-0011.pdf", "/repo/2024/0011",
                LocalDateTime.of(2024, 6, 3, 9, 0), "sentencia absolutoria hurto simple falta pruebas"));
        expedientes.add(new E_Expediente(12, "exp-2024-0012.pdf", "/repo/2024/0012",
                LocalDateTime.of(2024, 6, 21, 9, 0), "recurso nulidad proceso administrativo sancion multa"));
        expedientes.add(new E_Expediente(13, "exp-2024-0013.pdf", "/repo/2024/0013",
                LocalDateTime.of(2024, 7, 9, 9, 0), "demanda civil peticion herencia sucesion intestada"));
        expedientes.add(new E_Expediente(14, "exp-2024-0014.pdf", "/repo/2024/0014",
                LocalDateTime.of(2024, 7, 25, 9, 0), "sentencia condenatoria homicidio calificado apelacion"));
        expedientes.add(new E_Expediente(15, "exp-2024-0015.pdf", "/repo/2024/0015",
                LocalDateTime.of(2024, 8, 10, 9, 0), "recurso apelacion sentencia civil incumplimiento contrato"));
    }

    /** Corresponde a "G_ModificarIndice -> DAO_Expediente : consultarExpedientes()". */
    public List<E_Expediente> consultarExpedientes() {
        return new ArrayList<>(expedientes);
    }

    /** Corresponde a "G_ModificarIndice -> DAO_Expediente : consultarExpedientesNuevos(fecha)". */
    public List<E_Expediente> consultarExpedientesNuevos(LocalDateTime fecha) {
        return expedientes.stream()
                .filter(e -> e.getFechaModificacion().isAfter(fecha))
                .toList();
    }

    /** Permite simular la llegada de un expediente nuevo (para probar Actualizar Índice). */
    public synchronized E_Expediente agregarExpediente(String nombreArchivo, String ruta, LocalDateTime fecha, String contenido) {
        int nuevoId = expedientes.stream().mapToInt(E_Expediente::getIdExpediente).max().orElse(0) + 1;
        E_Expediente nuevo = new E_Expediente(nuevoId, nombreArchivo, ruta, fecha, contenido);
        expedientes.add(nuevo);
        return nuevo;
    }

    /** Busca un expediente por id. Devuelve null si no existe. */
    public E_Expediente buscarPorId(int idExpediente) {
        return expedientes.stream()
                .filter(e -> e.getIdExpediente() == idExpediente)
                .findFirst()
                .orElse(null);
    }

    /** Busca por coincidencia parcial (sin distinguir mayúsculas) en el nombre de archivo. */
    public E_Expediente buscarPorNombre(String textoBusqueda) {
        String buscado = textoBusqueda.toLowerCase();
        return expedientes.stream()
                .filter(e -> e.getNombreArchivo().toLowerCase().contains(buscado))
                .findFirst()
                .orElse(null);
    }

    /**
     * Actualiza el contenido de un expediente existente y refresca su fecha de
     * modificación (para que quede elegible en consultarExpedientesNuevos()).
     */
    public boolean actualizarContenido(int idExpediente, String nuevoContenido) {
        E_Expediente exp = buscarPorId(idExpediente);
        if (exp == null) return false;
        exp.setContenidoSimulado(nuevoContenido);
        exp.setFechaModificacion(LocalDateTime.now());
        return true;
    }
}
