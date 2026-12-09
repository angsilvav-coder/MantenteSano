package cl.duoc.mantentesano.dao;

import cl.duoc.mantentesano.conexion.ConexionBD;
import cl.duoc.mantentesano.model.Cliente;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClienteDAOImpl implements ClienteDAO {
    @Override
    public List<Cliente> obtenerTodos() throws PersistenciaException {
        String sql = "SELECT rut, nombre, apellido, edad FROM cliente ORDER BY nombre, apellido, rut";
        List<Cliente> lista = new ArrayList<>();
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Cliente cliente = new Cliente(rs.getString("rut"), rs.getString("nombre"),
                        rs.getString("apellido"), rs.getInt("edad"));
                lista.add(cliente);
            }
            return lista;
        } catch (SQLException | IllegalArgumentException e) {
            throw new PersistenciaException("No fue posible obtener los clientes.", e);
        }
    }

    @Override
    public Cliente obtenerPorRut(String rut) throws PersistenciaException {
        String sql = "SELECT rut, nombre, apellido, edad FROM cliente WHERE rut = ?";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, rut);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Cliente(rs.getString("rut"), rs.getString("nombre"),
                            rs.getString("apellido"), rs.getInt("edad"));
                }
            }
            return null;
        } catch (SQLException | IllegalArgumentException e) {
            throw new PersistenciaException("No fue posible buscar el cliente.", e);
        }
    }

    @Override
    public void insertar(Cliente cliente) throws PersistenciaException {
        String sql = "INSERT INTO cliente (rut, nombre, apellido, edad) VALUES (?, ?, ?, ?)";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombre());
            ps.setString(3, cliente.getApellido());
            ps.setInt(4, cliente.getEdad());
            if (ps.executeUpdate() != 1) {
                throw new PersistenciaException("No fue posible registrar el cliente.");
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                throw new PersistenciaException("El RUT ya está registrado.", e);
            }
            throw new PersistenciaException("No fue posible registrar el cliente.", e);
        }
    }
}
