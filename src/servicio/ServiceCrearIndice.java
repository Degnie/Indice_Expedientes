package servicio;

import entidad.E_Expediente;
import util.NormalizadorUtil;
import java.util.*;

/** Servicio de negocio para la indexación inicial (Crear Índice). */
public class ServiceCrearIndice {

    /** Corresponde a "ServiceCrearIndice -> ServiceCrearIndice : leerArchivo(ruta)" (auto-mensaje). */
    public String leerArchivo(E_Expediente expediente) {
        return NormalizadorUtil.leerArchivo(expediente.getContenidoSimulado());
    }

    /** Corresponde a "ServiceCrearIndice -> ServiceCrearIndice : normalizarTexto(textoBruto)". */
    public List<String> normalizarTexto(String textoBruto) {
        return NormalizadorUtil.normalizarTexto(textoBruto);
    }

    /**
     * Corresponde a "G_ModificarIndice -> ServiceCrearIndice : indexarArchivos(listaExpedientes)":
     * procesa todos los expedientes y retorna el mapa docId -> tokens, insumo para
     * construir el nuevo E_IndiceInvertido.
     */
    public Map<Integer, List<String>> indexarArchivos(List<E_Expediente> expedientes) {
        Map<Integer, List<String>> resultado = new LinkedHashMap<>();
        for (E_Expediente exp : expedientes) {
            String textoBruto = leerArchivo(exp);
            List<String> tokens = normalizarTexto(textoBruto);
            resultado.put(exp.getIdExpediente(), tokens);
        }
        return resultado;
    }
}
