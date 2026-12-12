package org.example.videocentral.dao;

import java.util.List;
import org.example.videocentral.model.Consola;

public interface ConsolaDao {
    List<Consola> obtenerTodos() throws PersistenciaException;
    void insertar(Consola consola) throws PersistenciaException;
    void actualizar(Consola consola) throws PersistenciaException;
    void eliminar(String codigo) throws PersistenciaException;
}
