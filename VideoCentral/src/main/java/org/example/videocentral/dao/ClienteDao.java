package org.example.videocentral.dao;

import java.util.List;
import org.example.videocentral.model.Cliente;

public interface ClienteDao {
    List<Cliente> obtenerTodos() throws PersistenciaException;
    Cliente buscarPorRut(String rut) throws PersistenciaException;
    void insertar(Cliente cliente) throws PersistenciaException;
    void actualizar(Cliente cliente) throws PersistenciaException;
    void eliminar(String rut) throws PersistenciaException;
}
