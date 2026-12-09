package cl.duoc.mantentesano.dao;

import cl.duoc.mantentesano.conexion.ConexionBD;
import cl.duoc.mantentesano.model.Cliente;
import cl.duoc.mantentesano.model.EvaluacionCorporal;
import cl.duoc.mantentesano.model.EvaluacionInicial;
import cl.duoc.mantentesano.model.EvaluacionSeguimiento;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class EvaluacionDAOImpl implements EvaluacionDAO {
    private static final int TIPO_INICIAL = 1;
    private static final int TIPO_SEGUIMIENTO = 2;

    @Override
    public List<EvaluacionCorporal> obtenerTodos() throws PersistenciaException {
        String sql = """
                SELECT e.codigo, e.id_tipo, e.peso_actual, e.estatura, e.estado,
                       e.duracion_consulta, e.incluye_informe, e.peso_anterior,
                       e.cantidad_controles, c.rut, c.nombre, c.apellido, c.edad
                FROM evaluacion_corporal e
                INNER JOIN cliente c ON e.rut_cliente = c.rut
                ORDER BY e.codigo
                """;
        List<EvaluacionCorporal> lista = new ArrayList<>();
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String codigo = rs.getString("codigo");
                int idTipo = rs.getInt("id_tipo");
                Cliente cliente = new Cliente(rs.getString("rut"), rs.getString("nombre"),
                        rs.getString("apellido"), rs.getInt("edad"));
                double pesoActual = rs.getDouble("peso_actual");
                double estatura = rs.getDouble("estatura");
                EvaluacionCorporal evaluacion;
                if (idTipo == TIPO_INICIAL) {
                    evaluacion = new EvaluacionInicial(codigo, cliente, pesoActual, estatura,
                            rs.getInt("duracion_consulta"), rs.getBoolean("incluye_informe"));
                } else if (idTipo == TIPO_SEGUIMIENTO) {
                    evaluacion = new EvaluacionSeguimiento(codigo, cliente, pesoActual, estatura,
                            rs.getDouble("peso_anterior"), rs.getInt("cantidad_controles"));
                } else {
                    throw new PersistenciaException("El tipo de evaluación no es válido.");
                }
                evaluacion.setEstado(rs.getString("estado"));
                lista.add(evaluacion);
            }
            return lista;
        } catch (SQLException | IllegalArgumentException e) {
            throw new PersistenciaException("No fue posible obtener las evaluaciones.", e);
        }
    }

    @Override
    public void insertar(EvaluacionCorporal evaluacion) throws PersistenciaException {
        String sql = """
                INSERT INTO evaluacion_corporal (id_tipo, rut_cliente, peso_actual, estatura,
                    estado, duracion_consulta, incluye_informe, peso_anterior, cantidad_controles, codigo)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        if (!"Pendiente".equals(evaluacion.getEstado())) {
            throw new PersistenciaException("Una evaluación nueva debe estar pendiente.");
        }
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            asignarDatos(ps, evaluacion);
            ps.setString(10, evaluacion.getCodigo());
            if (ps.executeUpdate() != 1) {
                throw new PersistenciaException("No fue posible registrar la evaluación.");
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                throw new PersistenciaException("El código de evaluación ya está registrado.", e);
            }
            throw new PersistenciaException("No fue posible registrar la evaluación.", e);
        }
    }

    @Override
    public void actualizar(EvaluacionCorporal evaluacion) throws PersistenciaException {
        String sql = """
                UPDATE evaluacion_corporal
                SET id_tipo = ?, rut_cliente = ?, peso_actual = ?, estatura = ?, estado = ?,
                    duracion_consulta = ?, incluye_informe = ?, peso_anterior = ?, cantidad_controles = ?
                WHERE codigo = ?
                """;
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            asignarDatos(ps, evaluacion);
            ps.setString(10, evaluacion.getCodigo());
            if (ps.executeUpdate() != 1) {
                throw new PersistenciaException("No fue posible actualizar la evaluación.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible actualizar la evaluación.", e);
        }
    }

    @Override
    public void eliminar(String codigo) throws PersistenciaException {
        String sql = "DELETE FROM evaluacion_corporal WHERE codigo = ?";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigo);
            if (ps.executeUpdate() != 1) {
                throw new PersistenciaException("No fue posible eliminar la evaluación.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible eliminar la evaluación.", e);
        }
    }

    private void asignarDatos(PreparedStatement ps, EvaluacionCorporal evaluacion)
            throws SQLException, PersistenciaException {
        ps.setString(2, evaluacion.getCliente().getRut());
        ps.setDouble(3, evaluacion.getPesoActual());
        ps.setDouble(4, evaluacion.getEstatura());
        ps.setString(5, evaluacion.getEstado());
        if (evaluacion instanceof EvaluacionInicial inicial) {
            ps.setInt(1, TIPO_INICIAL);
            ps.setInt(6, inicial.getDuracionConsulta());
            ps.setBoolean(7, inicial.isIncluyeInforme());
            ps.setNull(8, Types.DOUBLE);
            ps.setNull(9, Types.INTEGER);
        } else if (evaluacion instanceof EvaluacionSeguimiento seguimiento) {
            ps.setInt(1, TIPO_SEGUIMIENTO);
            ps.setNull(6, Types.INTEGER);
            ps.setNull(7, Types.BOOLEAN);
            ps.setDouble(8, seguimiento.getPesoAnterior());
            ps.setInt(9, seguimiento.getCantidadControles());
        } else {
            throw new PersistenciaException("El tipo de evaluación no es válido.");
        }
    }
}
