package servicio;

import entidad.E_Expediente;
import util.NormalizadorUtil;
import java.util.*;

/** Servicio de negocio para el mantenimiento/reindexación incremental (Actualizar Índice). */
public class ServiceMantenerIndice {

    /** Corresponde a "ServiceMantenerIndice -> ServiceMantenerIndice : leerArchivo(ruta)". */
    public String leerArchivo(E_Expediente expediente) {
        return NormalizadorUtil.leerArchivo(expediente.getContenidoSimulado());
    }

    /** Corresponde a "ServiceMantenerIndice -> ServiceMantenerIndice : normalizarTexto(textoBruto)". */
    public List<String> normalizarTexto(String textoBruto) {
        return NormalizadorUtil.normalizarTexto(textoBruto);
    }

    /** Corresponde a "G_ModificarIndice -> ServiceMantenerIndice : indexarArchivos(listaExpedientes)". */
    public Map<Integer, List<String>> indexarArchivos(List<E_Expediente> expedientesNuevos) {
        Map<Integer, List<String>> resultado = new LinkedHashMap<>();
        for (E_Expediente exp : expedientesNuevos) {
            String textoBruto = leerArchivo(exp);
            List<String> tokens = normalizarTexto(textoBruto);
            resultado.put(exp.getIdExpediente(), tokens);
        }
        return resultado;
    }
}
