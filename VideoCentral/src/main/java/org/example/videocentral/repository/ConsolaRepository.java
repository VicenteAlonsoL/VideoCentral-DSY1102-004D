package org.example.videocentral.repository;

import java.util.List;
import org.example.videocentral.model.Cliente;
import org.example.videocentral.model.Consola;
import org.example.videocentral.dao.ClienteDao;
import org.example.videocentral.dao.ClienteMysqlDao;
import org.example.videocentral.dao.ConsolaDao;
import org.example.videocentral.dao.ConsolaMysqlDao;
import org.example.videocentral.dao.PersistenciaException;

public class ConsolaRepository {
    private final ConsolaDao consolaDao = new ConsolaMysqlDao();
    private final ClienteDao clienteDao = new ClienteMysqlDao();

    public List<Consola> listarConsolas() throws PersistenciaException {
        return consolaDao.obtenerTodos();
    }

    public List<Cliente> listarClientes() throws PersistenciaException {
        return clienteDao.obtenerTodos();
    }

    public void agregar(Consola consola) throws PersistenciaException {
        if (!codigoValido(consola.getCodigo())) {
            throw new IllegalArgumentException("Usa tres letras mayúsculas, un guion y tres dígitos. Ejemplo: RET-001.");
        }
        consola.validarCliente();
        consolaDao.insertar(consola);
    }

    private static boolean codigoValido(String codigo) {
        if (codigo.length() != 7 || codigo.charAt(3) != '-') {
            return false;
        }
        for (int i = 0; i < 3; i++) {
            char letra = codigo.charAt(i);
            if (letra < 'A' || letra > 'Z') {
                return false;
            }
        }
        for (int i = 4; i < codigo.length(); i++) {
            char digito = codigo.charAt(i);
            if (digito < '0' || digito > '9') {
                return false;
            }
        }
        return true;
    }

    public void editar(Consola consola) throws PersistenciaException {
        consola.validarCliente();
        consolaDao.actualizar(consola);
    }

    public void editarCliente(Cliente cliente) throws PersistenciaException {
        clienteDao.actualizar(cliente);
    }

    public void agregarCliente(Cliente cliente) throws PersistenciaException {
        clienteDao.insertar(cliente);
    }

    public void eliminar(Consola consola) throws PersistenciaException {
        consolaDao.eliminar(consola.getCodigo());
    }
}
