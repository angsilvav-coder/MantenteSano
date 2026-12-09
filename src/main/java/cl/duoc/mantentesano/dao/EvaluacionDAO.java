package cl.duoc.mantentesano.dao;

import cl.duoc.mantentesano.model.EvaluacionCorporal;
import java.util.List;

public interface EvaluacionDAO {
    List<EvaluacionCorporal> obtenerTodos() throws PersistenciaException;
    void insertar(EvaluacionCorporal evaluacion) throws PersistenciaException;
    void actualizar(EvaluacionCorporal evaluacion) throws PersistenciaException;
    void eliminar(String codigo) throws PersistenciaException;
}
