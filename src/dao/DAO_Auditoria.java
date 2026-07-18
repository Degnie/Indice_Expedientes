package dao;

import entidad.E_RegistroAuditoria;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/** DAO en memoria para el registro de auditoría. */
public class DAO_Auditoria implements IAuditoriaRepository {

    private final List<E_RegistroAuditoria> auditorias = new CopyOnWriteArrayList<>();

    /** Corresponde a "G_EliminarIndice -> DAO_Auditoria : insertAuditoria()". */
    public void insertAuditoria(E_RegistroAuditoria registro) {
        auditorias.add(registro);
    }

    public List<E_RegistroAuditoria> listar() {
        return new ArrayList<>(auditorias);
    }
}
