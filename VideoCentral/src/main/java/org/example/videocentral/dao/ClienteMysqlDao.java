package org.example.videocentral.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import org.example.videocentral.model.Cliente;
import org.example.videocentral.connection.ConexionBD;

public class ClienteMysqlDAO implements ClienteDAO {
    static Cliente leerCliente(ResultSet rs) throws SQLException {
        return new Cliente(rs.getString("rut"), rs.getString("nombre_completo"),
                rs.getString("correo"), rs.getString("telefono"));
    }

    @Override
    public List<Cliente> obtenerTodos() throws PersistenciaException {
        List<Cliente> clientes = new ArrayList<>();
        String sql = "SELECT rut, nombre_completo, correo, telefono FROM cliente ORDER BY rut";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                clientes.add(leerCliente(rs));
            }
            return clientes;
        } catch (SQLException | IllegalArgumentException e) {
            throw new PersistenciaException("No se pudieron listar los clientes.", e);
        }
    }

    @Override
    public Cliente buscarPorRut(String rut) throws PersistenciaException {
        String sql = "SELECT rut, nombre_completo, correo, telefono FROM cliente WHERE rut = ?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, rut);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return leerCliente(rs);
                }
                return null;
            }
        } catch (SQLException | IllegalArgumentException e) {
            throw new PersistenciaException("No se pudo consultar el cliente por RUT.", e);
        }
    }

    @Override
    public void insertar(Cliente cliente) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection()) {
            insertar(con, cliente);
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo registrar el cliente. Revisa si el RUT ya existe.", e);
        }
    }

    static void insertar(Connection con, Cliente cliente) throws SQLException {
        String sql = "INSERT INTO cliente (rut, nombre_completo, correo, telefono) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombreCompleto());
            ps.setString(3, cliente.getCorreo());
            ps.setString(4, cliente.getTelefono());
            if (ps.executeUpdate() != 1) {
                throw new SQLException("No se insertó el cliente.");
            }
        }
    }

    @Override
    public void actualizar(Cliente cliente) throws PersistenciaException {
        String sql = "UPDATE cliente SET nombre_completo = ?, correo = ?, telefono = ? WHERE rut = ?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, cliente.getNombreCompleto());
            ps.setString(2, cliente.getCorreo());
            ps.setString(3, cliente.getTelefono());
            ps.setString(4, cliente.getRut());
            if (ps.executeUpdate() != 1) {
                throw new SQLException("El RUT no existe.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo actualizar el cliente.", e);
        }
    }

    @Override
    public void eliminar(String rut) throws PersistenciaException {
        String sql = "DELETE FROM cliente WHERE rut = ?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, rut);
            if (ps.executeUpdate() != 1) {
                throw new SQLException("El RUT no existe.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo eliminar el cliente. Revisa si tiene consolas asociadas.", e);
        }
    }
}
