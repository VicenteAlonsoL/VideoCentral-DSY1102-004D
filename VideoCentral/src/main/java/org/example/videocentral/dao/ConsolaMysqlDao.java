package org.example.videocentral.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import org.example.videocentral.model.Cliente;
import org.example.videocentral.model.Consola;
import org.example.videocentral.model.NuevaGeneracion;
import org.example.videocentral.model.Retro;
import org.example.videocentral.connection.ConexionBD;

public class ConsolaMysqlDAO implements ConsolaDAO {
    @Override
    public List<Consola> obtenerTodos() throws PersistenciaException {
        List<Consola> consolas = new ArrayList<>();
        String sql = "SELECT c.codigo, c.marca, c.modelo, c.anio_adquisicion, c.tiene_garantia, c.estado, cl.rut, cl.nombre_completo, cl.correo, cl.telefono, r.formato_juego, r.es_original, n.capacidad_almacenamiento, n.con_accesorios " +
                "FROM consola c LEFT JOIN cliente cl ON cl.rut = c.rut_cliente LEFT JOIN retro r ON r.codigo = c.codigo LEFT JOIN nueva_generacion n ON n.codigo = c.codigo ORDER BY c.codigo";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                consolas.add(leerConsola(rs));
            }
            return consolas;
        } catch (SQLException | IllegalArgumentException e) {
            throw new PersistenciaException("No se pudieron cargar las consolas.", e);
        }
    }

    private Consola leerConsola(ResultSet rs) throws SQLException {
        String codigo = rs.getString("codigo");
        String marca = rs.getString("marca");
        String modelo = rs.getString("modelo");
        int anio = rs.getInt("anio_adquisicion");
        boolean garantia = rs.getBoolean("tiene_garantia");
        String estado = rs.getString("estado");
        Cliente cliente = "Arrendada".equals(estado) && rs.getString("rut") != null ? ClienteMysqlDAO.leerCliente(rs) : null;
        boolean esRetro = rs.getString("formato_juego") != null;
        boolean esNueva = rs.getObject("capacidad_almacenamiento") != null;
        if (esRetro == esNueva) {
            throw new SQLException("La consola " + codigo + " debe tener exactamente un tipo.");
        }
        Consola consola;
        if (esRetro) {
            consola = new Retro(codigo, marca, modelo, anio, garantia, cliente,
                    rs.getString("formato_juego"), rs.getBoolean("es_original"));
        } else {
            consola = new NuevaGeneracion(codigo, marca, modelo, anio, garantia, cliente,
                    rs.getBoolean("con_accesorios"), rs.getInt("capacidad_almacenamiento"));
        }
        consola.setEstado(estado);
        return consola;
    }

    @Override
    public void insertar(Consola consola) throws PersistenciaException {
        guardar(consola, false);
    }

    @Override
    public void actualizar(Consola consola) throws PersistenciaException {
        guardar(consola, true);
    }

    private void guardar(Consola consola, boolean editar) throws PersistenciaException {
        String sql = "INSERT INTO consola (marca, modelo, anio_adquisicion, tiene_garantia, rut_cliente, estado, codigo) VALUES (?, ?, ?, ?, ?, ?, ?)";
        if (editar) {
            sql = "UPDATE consola SET marca = ?, modelo = ?, anio_adquisicion = ?, tiene_garantia = ?, rut_cliente = ?, estado = ? WHERE codigo = ?";
        }
        try (Connection con = ConexionBD.getConnection()) {
            con.setAutoCommit(false);
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, consola.getMarca());
                ps.setString(2, consola.getModelo());
                ps.setInt(3, consola.getAnioAdquisicion());
                ps.setBoolean(4, consola.getTieneGarantia());
                ps.setString(5, consola.getCliente() == null ? null : consola.getCliente().getRut());
                ps.setString(6, consola.getEstado());
                ps.setString(7, consola.getCodigo());
                if (ps.executeUpdate() != 1) {
                    throw new SQLException("El código de consola no existe.");
                }
                if (editar){
                    int eliminados = borrarDetalle(con, "DELETE FROM retro WHERE codigo = ?", consola.getCodigo());
                    eliminados += borrarDetalle(con, "DELETE FROM nueva_generacion WHERE codigo = ?", consola.getCodigo());
                    if (eliminados != 1) {
                        throw new SQLException("La consola debe tener un detalle de tipo.");
                    }
                }
                insertarDetalle(con, consola);
                con.commit();
            } catch (SQLException e) {
                try {
                    con.rollback();
                } catch (SQLException errorRollback) {
                    e.addSuppressed(errorRollback);
                }
                throw e;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo guardar la consola " + consola.getCodigo()
                    + ". Revisa el código y el cliente asociado.", e);
        }
    }

    private int borrarDetalle(Connection con, String sql, String codigo) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigo);
            return ps.executeUpdate();
        }
    }

    private void insertarDetalle(Connection con, Consola consola) throws SQLException {
        if (consola instanceof Retro) {
            Retro retro = (Retro) consola;
            String sql = "INSERT INTO retro (codigo, formato_juego, es_original) VALUES (?, ?, ?)";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, retro.getCodigo());
                ps.setString(2, retro.getFormatoJuego());
                ps.setBoolean(3, retro.getEsOriginal());
                if (ps.executeUpdate() != 1) {
                    throw new SQLException("No se guardó el detalle de la consola.");
                }
            }
        } else if (consola instanceof NuevaGeneracion) {
            NuevaGeneracion nueva = (NuevaGeneracion) consola;
            String sql = "INSERT INTO nueva_generacion (codigo, capacidad_almacenamiento, con_accesorios) VALUES (?, ?, ?)";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, nueva.getCodigo());
                ps.setInt(2, nueva.getCapacidadAlmacenamiento());
                ps.setBoolean(3, nueva.getConAccesorios());
                if (ps.executeUpdate() != 1) {
                    throw new SQLException("No se guardó el detalle de la consola.");
                }
            }
        } else {
            throw new SQLException("Tipo de consola desconocido.");
        }
    }

    @Override
    public void eliminar(String codigo) throws PersistenciaException {
        String sql = "DELETE FROM consola WHERE codigo = ?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigo);
            if (ps.executeUpdate() != 1) {
                throw new SQLException("El código de consola no existe.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo eliminar la consola " + codigo + ".", e);
        }
    }
}
