package cl.duoc.mantentesano.dao;

import cl.duoc.mantentesano.model.Cliente;
import java.util.List;

public interface ClienteDAO {
    List<Cliente> obtenerTodos() throws PersistenciaException;
    Cliente obtenerPorRut(String rut) throws PersistenciaException;
    void insertar(Cliente cliente) throws PersistenciaException;
}
