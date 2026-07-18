package presentacion;

import control.G_ConsultarIndice;
import java.util.Map;

/** Interfaz de consola para "Consultar Estado del Índice" (Read). */
public class IU_ConsultarIndice {

    private final G_ConsultarIndice control;

    public IU_ConsultarIndice(G_ConsultarIndice control) {
        this.control = control;
    }

    /** Corresponde a "Administrador -> IU_ConsultarIndice : Consultar Indice". */
    public void consultarIndice() {
        System.out.println("=== Consultar Estado del Índice ===");
        Map<String, Object> stats = control.consultarEstadoIndice();
        mostrarEstadisticas(stats);
    }

    /** Corresponde a "G_ConsultarIndice -> IU_ConsultarIndice : mostrarEstadisticas()". */
    private void mostrarEstadisticas(Map<String, Object> stats) {
        if (!(Boolean) stats.getOrDefault("existeIndice", false)) {
            System.out.println("El índice aún no ha sido construido.");
            return;
        }
        System.out.println("Términos indexados      : " + stats.get("totalTerminos"));
        System.out.println("Registros en el índice   : " + stats.get("totalRegistros"));
        System.out.println("Última actualización     : " + stats.get("fechaUltimaActualizacion"));
    }
}
