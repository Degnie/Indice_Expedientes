package presentacion;

import control.G_ModificarIndice;
import java.util.Map;

/** Interfaz de consola para "Actualizar Índice" (Update / reindexación incremental). */
public class IU_ModificarIndice {

    private final G_ModificarIndice control;

    public IU_ModificarIndice(G_ModificarIndice control) {
        this.control = control;
    }

    /** Corresponde a "Administrador -> IU_ModificarIndice : Actualizar Indice" + confirmación. */
    public void actualizarIndice(boolean confirmar) {
        System.out.println("=== Actualizar Índice (reindexación incremental) ===");
        if (!confirmar) {
            System.out.println("Operación cancelada por el administrador.");
            return;
        }
        Map<String, Object> resultado = control.actualizarIndice();
        System.out.println("Expedientes nuevos procesados: " + resultado.getOrDefault("expedientesNuevos", 0));
        System.out.println(">> " + resultado.get("mensaje"));
    }
}
