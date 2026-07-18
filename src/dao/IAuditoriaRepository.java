package dao;

import entidad.E_RegistroAuditoria;
import java.util.List;

/**
 * Contrato de persistencia de auditoría. DAO_Auditoria es la implementación
 * en memoria; una futura OracleAuditoriaRepositoryImpl (JDBC) implementará
 * este mismo contrato sin que Control tenga que cambiar.
 */
public interface IAuditoriaRepository {
    void insertAuditoria(E_RegistroAuditoria registro);
    List<E_RegistroAuditoria> listar();
}
