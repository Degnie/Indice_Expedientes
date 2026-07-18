package dao;

import entidad.E_Expediente;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Implementación JDBC de IExpedienteRepository sobre la tabla EXPEDIENTE (ver sql/01_schema.sql). */
public class OracleExpedienteRepositoryImpl implements IExpedienteRepository {

    @Override
    public List<E_Expediente> consultarExpedientes() {
        String sql = "SELECT id_expediente, nombre_archivo, ruta_almacenamiento, fecha_modificacion, contenido_simulado "
                + "FROM expediente ORDER BY id_expediente";
        List<E_Expediente> resultado = new ArrayList<>();
        try (Connection con = ConexionOracle.abrir();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                resultado.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al consultar expedientes en Oracle", e);
        }
        return resultado;
    }

    @Override
    public List<E_Expediente> consultarExpedientesNuevos(LocalDateTime fecha) {
        String sql = "SELECT id_expediente, nombre_archivo, ruta_almacenamiento, fecha_modificacion, contenido_simulado "
                + "FROM expediente WHERE fecha_modificacion > ? ORDER BY id_expediente";
        List<E_Expediente> resultado = new ArrayList<>();
        try (Connection con = ConexionOracle.abrir();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setTimestamp(1, Timestamp.valueOf(fecha));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    resultado.add(mapear(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al consultar expedientes nuevos en Oracle", e);
        }
        return resultado;
    }

    @Override
    public E_Expediente agregarExpediente(String nombreArchivo, String ruta, LocalDateTime fecha, String contenido) {
        try (Connection con = ConexionOracle.abrir()) {
            int nuevoId;
            try (PreparedStatement psSeq = con.prepareStatement("SELECT seq_expediente.NEXTVAL FROM dual");
                 ResultSet rs = psSeq.executeQuery()) {
                rs.next();
                nuevoId = rs.getInt(1);
            }
            String sqlInsert = "INSERT INTO expediente (id_expediente, nombre_archivo, ruta_almacenamiento, fecha_modificacion, contenido_simulado) "
                    + "VALUES (?, ?, ?, ?, ?)";
            try (PreparedStatement ps = con.prepareStatement(sqlInsert)) {
                ps.setInt(1, nuevoId);
                ps.setString(2, nombreArchivo);
                ps.setString(3, ruta);
                ps.setTimestamp(4, Timestamp.valueOf(fecha));
                ps.setString(5, contenido);
                ps.executeUpdate();
            }
            return new E_Expediente(nuevoId, nombreArchivo, ruta, fecha, contenido);
        } catch (SQLException e) {
            throw new RuntimeException("Error al insertar expediente en Oracle", e);
        }
    }

    @Override
    public E_Expediente buscarPorId(int idExpediente) {
        String sql = "SELECT id_expediente, nombre_archivo, ruta_almacenamiento, fecha_modificacion, contenido_simulado "
                + "FROM expediente WHERE id_expediente = ?";
        try (Connection con = ConexionOracle.abrir();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idExpediente);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar expediente por id en Oracle", e);
        }
    }

    @Override
    public E_Expediente buscarPorNombre(String textoBusqueda) {
        String sql = "SELECT id_expediente, nombre_archivo, ruta_almacenamiento, fecha_modificacion, contenido_simulado "
                + "FROM expediente WHERE LOWER(nombre_archivo) LIKE '%' || LOWER(?) || '%' "
                + "FETCH FIRST 1 ROWS ONLY";
        try (Connection con = ConexionOracle.abrir();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, textoBusqueda);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar expediente por nombre en Oracle", e);
        }
    }

    @Override
    public boolean actualizarContenido(int idExpediente, String nuevoContenido) {
        String sql = "UPDATE expediente SET contenido_simulado = ?, fecha_modificacion = ? WHERE id_expediente = ?";
        try (Connection con = ConexionOracle.abrir();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nuevoContenido);
            ps.setTimestamp(2, Timestamp.valueOf(LocalDateTime.now()));
            ps.setInt(3, idExpediente);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error al actualizar contenido de expediente en Oracle", e);
        }
    }

    private E_Expediente mapear(ResultSet rs) throws SQLException {
        return new E_Expediente(
                rs.getInt("id_expediente"),
                rs.getString("nombre_archivo"),
                rs.getString("ruta_almacenamiento"),
                rs.getTimestamp("fecha_modificacion").toLocalDateTime(),
                rs.getString("contenido_simulado")
        );
    }
}
