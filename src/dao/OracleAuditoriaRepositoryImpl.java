package dao;

import entidad.E_RegistroAuditoria;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Implementación JDBC de IAuditoriaRepository sobre la tabla AUDITORIA (ver sql/01_schema.sql). */
public class OracleAuditoriaRepositoryImpl implements IAuditoriaRepository {

    @Override
    public void insertAuditoria(E_RegistroAuditoria registro) {
        try (Connection con = ConexionOracle.abrir()) {
            int nuevoId;
            try (PreparedStatement psSeq = con.prepareStatement("SELECT seq_auditoria.NEXTVAL FROM dual");
                 ResultSet rs = psSeq.executeQuery()) {
                rs.next();
                nuevoId = rs.getInt(1);
            }
            String sql = "INSERT INTO auditoria (id_auditoria, accion, motivo, fecha, datos_afectados) VALUES (?, ?, ?, ?, ?)";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, nuevoId);
                ps.setString(2, registro.getAccion());
                ps.setString(3, registro.getMotivo());
                ps.setTimestamp(4, Timestamp.valueOf(registro.getFecha()));
                ps.setString(5, registro.getDatosAfectados());
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al insertar auditoria en Oracle", e);
        }
    }

    @Override
    public List<E_RegistroAuditoria> listar() {
        String sql = "SELECT id_auditoria, accion, motivo, fecha, datos_afectados FROM auditoria ORDER BY id_auditoria";
        List<E_RegistroAuditoria> resultado = new ArrayList<>();
        try (Connection con = ConexionOracle.abrir();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                resultado.add(E_RegistroAuditoria.reconstruir(
                        rs.getInt("id_auditoria"),
                        rs.getString("accion"),
                        rs.getString("motivo"),
                        rs.getTimestamp("fecha").toLocalDateTime(),
                        rs.getString("datos_afectados")
                ));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al listar auditoria en Oracle", e);
        }
        return resultado;
    }
}
