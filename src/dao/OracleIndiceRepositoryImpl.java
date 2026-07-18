package dao;

import entidad.E_IndiceInvertido;
import entidad.E_IndiceInvertido.Posting;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementación JDBC de IIndiceRepository sobre REGISTRO_INDICE + INDICE_METADATA
 * (ver sql/01_schema.sql). La tabla es la fuente de verdad; E_IndiceInvertido se
 * reconstruye en memoria en cada lectura solo como vista temporal para que
 * Control/Servicio operen igual que con la versión en memoria pura.
 */
public class OracleIndiceRepositoryImpl implements IIndiceRepository {

    @Override
    public void insertarIndiceCompleto(E_IndiceInvertido nuevoIndice) {
        try (Connection con = ConexionOracle.abrir()) {
            con.setAutoCommit(false);
            try (Statement st = con.createStatement()) {
                st.executeUpdate("DELETE FROM registro_indice");
            }
            insertarPostings(con, todosLosPostings(nuevoIndice));
            actualizarFechaIndexacion(con, LocalDateTime.now());
            con.commit();
        } catch (SQLException e) {
            throw new RuntimeException("Error al insertar indice completo en Oracle", e);
        }
    }

    @Override
    public E_IndiceInvertido selectIndice() {
        return cargarIndiceActual();
    }

    @Override
    public LocalDateTime consultaUltimaFechaIndexada() {
        try (Connection con = ConexionOracle.abrir();
             PreparedStatement ps = con.prepareStatement("SELECT fecha_ultima_indexacion FROM indice_metadata WHERE id = 1");
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                Timestamp ts = rs.getTimestamp(1);
                return ts == null ? null : ts.toLocalDateTime();
            }
            return null;
        } catch (SQLException e) {
            throw new RuntimeException("Error al consultar fecha de indexacion en Oracle", e);
        }
    }

    @Override
    public void merge(E_IndiceInvertido indiceParcial) {
        try (Connection con = ConexionOracle.abrir()) {
            con.setAutoCommit(false);
            insertarPostings(con, todosLosPostings(indiceParcial));
            actualizarFechaIndexacion(con, LocalDateTime.now());
            con.commit();
        } catch (SQLException e) {
            throw new RuntimeException("Error al fusionar indice en Oracle", e);
        }
    }

    @Override
    public E_IndiceInvertido consultarIndice() {
        return cargarIndiceActual();
    }

    @Override
    public int deleteIndice(String criterio) {
        String sql = "DELETE FROM registro_indice WHERE LOWER(termino) = LOWER(?) "
                + "OR TO_CHAR(id_expediente) = ? OR TO_CHAR(id_registro) = ?";
        try (Connection con = ConexionOracle.abrir();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, criterio);
            ps.setString(2, criterio);
            ps.setString(3, criterio);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al borrar del indice en Oracle", e);
        }
    }

    @Override
    public boolean existeIndice() {
        return consultaUltimaFechaIndexada() != null;
    }

    @Override
    public int eliminarPorExpediente(int idExpediente) {
        String sql = "DELETE FROM registro_indice WHERE id_expediente = ?";
        try (Connection con = ConexionOracle.abrir();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idExpediente);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al eliminar postings de expediente en Oracle", e);
        }
    }

    @Override
    public Posting deleteIndicePorIdRegistro(int idRegistro) {
        String sqlSelect = "SELECT id_registro, id_expediente, termino, frecuencia FROM registro_indice WHERE id_registro = ?";
        String sqlDelete = "DELETE FROM registro_indice WHERE id_registro = ?";
        try (Connection con = ConexionOracle.abrir()) {
            Posting encontrado = null;
            try (PreparedStatement ps = con.prepareStatement(sqlSelect)) {
                ps.setInt(1, idRegistro);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        encontrado = new Posting(rs.getInt("id_registro"), rs.getInt("id_expediente"),
                                rs.getString("termino"), rs.getInt("frecuencia"));
                    }
                }
            }
            if (encontrado == null) return null;
            try (PreparedStatement ps = con.prepareStatement(sqlDelete)) {
                ps.setInt(1, idRegistro);
                ps.executeUpdate();
            }
            return encontrado;
        } catch (SQLException e) {
            throw new RuntimeException("Error al eliminar registro puntual en Oracle", e);
        }
    }

    // ---------------------------------------------------------------
    // Utilitarios internos
    // ---------------------------------------------------------------

    private List<Posting> todosLosPostings(E_IndiceInvertido indice) {
        List<Posting> resultado = new ArrayList<>();
        for (List<Posting> postings : indice.getIndice().values()) {
            resultado.addAll(postings);
        }
        return resultado;
    }

    private void insertarPostings(Connection con, List<Posting> postings) throws SQLException {
        String sqlSeq = "SELECT seq_registro_indice.NEXTVAL FROM dual";
        String sqlInsert = "INSERT INTO registro_indice (id_registro, id_expediente, termino, frecuencia) VALUES (?, ?, ?, ?)";
        try (PreparedStatement psSeq = con.prepareStatement(sqlSeq);
             PreparedStatement psInsert = con.prepareStatement(sqlInsert)) {
            for (Posting p : postings) {
                int nuevoId;
                try (ResultSet rs = psSeq.executeQuery()) {
                    rs.next();
                    nuevoId = rs.getInt(1);
                }
                psInsert.setInt(1, nuevoId);
                psInsert.setInt(2, p.getIdExpediente());
                psInsert.setString(3, p.getTermino());
                psInsert.setInt(4, p.getFrecuenciaDocumental());
                psInsert.executeUpdate();
            }
        }
    }

    private void actualizarFechaIndexacion(Connection con, LocalDateTime fecha) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(
                "UPDATE indice_metadata SET fecha_ultima_indexacion = ? WHERE id = 1")) {
            ps.setTimestamp(1, Timestamp.valueOf(fecha));
            ps.executeUpdate();
        }
    }

    private E_IndiceInvertido cargarIndiceActual() {
        LocalDateTime fecha = consultaUltimaFechaIndexada();
        if (fecha == null) return null;

        String sql = "SELECT id_registro, id_expediente, termino, frecuencia FROM registro_indice";
        List<Posting> postings = new ArrayList<>();
        try (Connection con = ConexionOracle.abrir();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                postings.add(new Posting(rs.getInt("id_registro"), rs.getInt("id_expediente"),
                        rs.getString("termino"), rs.getInt("frecuencia")));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al cargar el indice desde Oracle", e);
        }
        return E_IndiceInvertido.desdePostings(postings, fecha);
    }
}
