package dao;

import entidad.E_IndiceInvertido;
import java.time.LocalDateTime;

/**
 * Contrato de persistencia del índice invertido. DAO_Indice es la implementación
 * en memoria; una futura OracleIndiceRepositoryImpl (JDBC) implementará este
 * mismo contrato sin que Control tenga que cambiar.
 */
public interface IIndiceRepository {
    void insertarIndiceCompleto(E_IndiceInvertido nuevoIndice);
    E_IndiceInvertido selectIndice();
    LocalDateTime consultaUltimaFechaIndexada();
    void merge(E_IndiceInvertido indiceParcial);
    E_IndiceInvertido consultarIndice();
    int deleteIndice(String criterio);
    E_IndiceInvertido.Posting deleteIndicePorIdRegistro(int idRegistro);
    boolean existeIndice();
    int eliminarPorExpediente(int idExpediente);
}
