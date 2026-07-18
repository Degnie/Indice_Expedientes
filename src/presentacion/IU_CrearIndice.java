package presentacion;

import control.G_ModificarIndice;
import java.util.Map;

/** Interfaz de consola para "Generar Índice" (Create). */
public class IU_CrearIndice {

    private final G_ModificarIndice control;

    public IU_CrearIndice(G_ModificarIndice control) {
        this.control = control;
    }

    /** Corresponde a "Administrador -> IU_CrearIndice : Indexar" + confirmación. */
    public void indexar(boolean confirmar) {
        System.out.println("=== Generar Índice ===");
        if (!confirmar) {
            System.out.println("Operación cancelada por el administrador.");
            return;
        }
        Map<String, Object> resultado = control.iniciarIndexacion();
        mostrarResultado(resultado);
    }

    private void mostrarResultado(Map<String, Object> r) {
        System.out.println("Expedientes indexados : " + r.get("expedientesIndexados"));
        System.out.println("Registros generados    : " + r.get("totalRegistros"));
        System.out.println("Términos únicos         : " + r.get("totalTerminos"));
        System.out.println(">> " + r.get("mensaje"));
    }
}
