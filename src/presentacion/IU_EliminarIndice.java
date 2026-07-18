package presentacion;

import control.G_EliminarIndice;
import java.util.Map;

/** Interfaz de consola para "Eliminar Registro de Índice" (Delete). */
public class IU_EliminarIndice {

    private final G_EliminarIndice control;

    public IU_EliminarIndice(G_EliminarIndice control) {
        this.control = control;
    }

    /**
     * Corresponde al flujo: "Eliminar indice" -> "Mostrar advertencia" -> "Pedir motivo"
     * -> "Ingresar motivo" -> "eliminar(motivo)" -> "Borrado con exito".
     */
    public void eliminarRegistro(String criterio, String motivo) {
        System.out.println("=== Eliminar Registro de Índice ===");
        System.out.println("Advertencia: esta acción eliminará permanentemente el/los registro(s) "
                + "que coincidan con \"" + criterio + "\" y quedará registrada en auditoría.");
        System.out.println("Motivo ingresado: " + motivo);

        Map<String, Object> resultado = control.eliminar(criterio, motivo);

        if ((Boolean) resultado.get("exito")) {
            System.out.println("Registros eliminados: " + resultado.get("registrosEliminados"));
            System.out.println("Auditoría generada con id: " + resultado.get("idAuditoria"));
        }
        System.out.println(">> " + resultado.get("mensaje"));
    }
}
