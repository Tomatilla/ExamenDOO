package cl.duoc.examen.dao;

import cl.duoc.examen.database.ConexionBD;
import cl.duoc.examen.model.Cliente;
import cl.duoc.examen.model.Producto;
import cl.duoc.examen.model.ReservaFoto;
import cl.duoc.examen.model.Retrato;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MySQLFotoLumenDAO implements FotoLumenDAO {

    private Cliente crearCliente(ResultSet rs) throws SQLException {
        return new Cliente(rs.getString("codigo"), rs.getString("nombre"), rs.getString("correo"));
    }

    private ReservaFoto crearReserva(ResultSet rs, Cliente cliente) throws SQLException {
        String tipo = rs.getString("tipo");
        String codigo = rs.getString("codigo");
        String descripcion = rs.getString("descripcion");
        int sesiones = rs.getInt("sesiones");
        String estado = rs.getString("estado");

        if ("RETRATO".equals(tipo)) {
            String fondo = "SIMPLE".equals(rs.getString("fondo"))
                    ? Retrato.FONDO_SIMPLE : Retrato.FONDO_ESPECIAL;
            return new Retrato(codigo, descripcion, sesiones, estado, cliente,
                    rs.getInt("personas"), fondo);
        }

        String escala = "PEQUENA".equals(rs.getString("escala"))
                ? Producto.ESCALA_PEQUENA : Producto.ESCALA_GRANDE;
        String edicion = "BASICA".equals(rs.getString("edicion"))
                ? Producto.EDICION_BASICA : Producto.EDICION_AVANZADA;
        return new Producto(codigo, descripcion, sesiones, estado, cliente, escala, edicion);
    }

    @Override
    public List<Cliente> listarClientes() throws PersistenciaException {
        List<Cliente> lista = new ArrayList<>();
        String sql = "SELECT codigo, nombre, correo FROM cliente ORDER BY nombre";
        try (Connection cn = ConexionBD.abrir();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(crearCliente(rs));
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudieron cargar los clientes.", e);
        }
    }

    @Override
    public List<ReservaFoto> listarReservas() throws PersistenciaException {
        return consultarReservas(null);
    }

    @Override
    public List<ReservaFoto> listarReservas(String codigoCliente) throws PersistenciaException {
        return consultarReservas(codigoCliente);
    }

   private List<ReservaFoto> consultarReservas(String codigoCliente) throws PersistenciaException {
        List<ReservaFoto> lista = new ArrayList<>();
        String sql = "SELECT r.codigo, r.tipo, r.descripcion, r.sesiones, r.estado, "
                + "r.personas, r.fondo, r.escala, r.edicion, c.codigo AS cliente_codigo, "
                + "c.nombre, c.correo FROM reserva_foto r JOIN cliente c "
                + "ON r.cliente_codigo = c.codigo"
                + (codigoCliente == null ? "" : " WHERE r.cliente_codigo = ?")
                + " ORDER BY r.codigo";
        try (Connection cn = ConexionBD.abrir(); PreparedStatement ps = cn.prepareStatement(sql)) {
            if (codigoCliente != null) ps.setString(1, codigoCliente);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Cliente cliente = new Cliente(rs.getString("cliente_codigo"),
                            rs.getString("nombre"), rs.getString("correo"));
                    lista.add(crearReserva(rs, cliente));
                }
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudieron cargar las solicitudes", e);
        }
    }

    @Override
    public void insertarCliente(Cliente cliente) throws PersistenciaException {
        String sql = "INSERT INTO cliente(codigo, nombre, correo) VALUES(?,?,?)";
        try (Connection cn = ConexionBD.abrir(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, cliente.getCodigo());
            ps.setString(2, cliente.getNombre());
            ps.setString(3, cliente.getCorreo());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo registrar el cliente: " + e.getMessage(), e);
        }
    }

    @Override
    public void actualizarCliente(Cliente cliente) throws PersistenciaException {
        String sql = "UPDATE cliente SET nombre=?, correo=? WHERE codigo=?";
        try (Connection cn = ConexionBD.abrir(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, cliente.getNombre());
            ps.setString(2, cliente.getCorreo());
            ps.setString(3, cliente.getCodigo());
            if (ps.executeUpdate() == 0) throw new SQLException("El cliente ya no existe.");
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo actualizar el cliente: " + e.getMessage(), e);
        }
    }

    @Override
    public void eliminarCliente(String codigo) throws PersistenciaException {
        String sql = "DELETE FROM cliente WHERE codigo=?";
        try (Connection cn = ConexionBD.abrir(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, codigo);
            if (ps.executeUpdate() == 0) throw new SQLException("No se encontró el cliente.");
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new PersistenciaException("El cliente tiene solicitudes asociadas y no puede eliminarse.", e);
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo eliminar el cliente: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean existeCodigoCliente(String codigo) throws PersistenciaException {
        String sql = "SELECT 1 FROM cliente WHERE codigo=?";
        try (Connection cn = ConexionBD.abrir(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo validar el código de cliente.", e);
        }
    }

    @Override
    public int contarReservasDeCliente(String codigoCliente) throws PersistenciaException {
        String sql = "SELECT COUNT(*) FROM reserva_foto WHERE cliente_codigo=?";
        try (Connection cn = ConexionBD.abrir(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, codigoCliente);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudieron contar las solicitudes del cliente.", e);
        }
    }

    private void asignarParametrosReserva(PreparedStatement ps, ReservaFoto reserva) throws SQLException {
        ps.setString(1, reserva.getCodigo());
        ps.setString(2, reserva instanceof Retrato ? "RETRATO" : "PRODUCTO");
        ps.setString(3, reserva.getDescripcion());
        ps.setInt(4, reserva.getSesiones());
        ps.setString(5, reserva.getEstado());
        ps.setString(6, reserva.getCliente().getCodigo());
        if (reserva instanceof Retrato) {
            Retrato retrato = (Retrato) reserva;
            ps.setInt(7, retrato.getPersonas());
            ps.setString(8, "Simple".equals(retrato.getFondo()) ? "SIMPLE" : "ESPECIAL");
            ps.setNull(9, Types.VARCHAR);
            ps.setNull(10, Types.VARCHAR);
        } else {
            Producto producto = (Producto) reserva;
            ps.setNull(7, Types.INTEGER);
            ps.setNull(8, Types.VARCHAR);
            ps.setString(9, Producto.ESCALA_PEQUENA.equals(producto.getEscala()) ? "PEQUENA" : "GRANDE");
            ps.setString(10, Producto.EDICION_BASICA.equals(producto.getEdicion()) ? "BASICA" : "AVANZADA");
        }
    }

    @Override
    public void insertarReserva(ReservaFoto reserva) throws PersistenciaException {
        String sql = "INSERT INTO reserva_foto(codigo,tipo,descripcion,sesiones,estado,cliente_codigo,personas,fondo,escala,edicion) VALUES(?,?,?,?,?,?,?,?,?,?)";
        try (Connection cn = ConexionBD.abrir(); PreparedStatement ps = cn.prepareStatement(sql)) {
            asignarParametrosReserva(ps, reserva);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo guardar la solicitud: " + e.getMessage(), e);
        }
    }

    @Override
    public void actualizarReserva(ReservaFoto reserva) throws PersistenciaException {
        String sql = "UPDATE reserva_foto SET tipo=?,descripcion=?,sesiones=?,estado=?,cliente_codigo=?,personas=?,fondo=?,escala=?,edicion=? WHERE codigo=?";
        try (Connection cn = ConexionBD.abrir(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, reserva instanceof Retrato ? "RETRATO" : "PRODUCTO");
            ps.setString(2, reserva.getDescripcion());
            ps.setInt(3, reserva.getSesiones());
            ps.setString(4, reserva.getEstado());
            ps.setString(5, reserva.getCliente().getCodigo());
            if (reserva instanceof Retrato) {
                Retrato retrato = (Retrato) reserva;
                ps.setInt(6, retrato.getPersonas());
                ps.setString(7, "Simple".equals(retrato.getFondo()) ? "SIMPLE" : "ESPECIAL");
                ps.setNull(8, Types.VARCHAR);
                ps.setNull(9, Types.VARCHAR);
            } else {
                Producto producto = (Producto) reserva;
                ps.setNull(6, Types.INTEGER);
                ps.setNull(7, Types.VARCHAR);
                ps.setString(8, Producto.ESCALA_PEQUENA.equals(producto.getEscala()) ? "PEQUENA" : "GRANDE");
                ps.setString(9, Producto.EDICION_BASICA.equals(producto.getEdicion()) ? "BASICA" : "AVANZADA");
            }
            ps.setString(10, reserva.getCodigo());
            if (ps.executeUpdate() == 0) throw new SQLException("La solicitud ya no existe.");
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo actualizar la solicitud: " + e.getMessage(), e);
        }
    }

    @Override
    public void eliminarReserva(String codigo) throws PersistenciaException {
        String sql = "DELETE FROM reserva_foto WHERE codigo=?";
        try (Connection cn = ConexionBD.abrir(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, codigo);
            if (ps.executeUpdate() == 0) throw new SQLException("No se encontró la solicitud.");
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo eliminar la solicitud: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean existeCodigoReserva(String codigo) throws PersistenciaException {
        String sql = "SELECT 1 FROM reserva_foto WHERE codigo=?";
        try (Connection cn = ConexionBD.abrir(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo validar el código de solicitud.", e);
        }
    }

    @Override
    public String siguienteCodigoReserva() throws PersistenciaException {
        return siguienteCodigo("reserva_foto", "FOT-");
    }

    @Override
    public String siguienteCodigoCliente() throws PersistenciaException {
        return siguienteCodigo("cliente", "ENT-");
    }

    private String siguienteCodigo(String tabla, String prefijo) throws PersistenciaException {
        String sql = "SELECT MAX(CAST(SUBSTRING(codigo, 5) AS UNSIGNED)) FROM " + tabla;
        try (Connection cn = ConexionBD.abrir(); PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return prefijo + String.format("%04d", rs.getInt(1) + 1);
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo generar el siguiente código.", e);
        }
    }
}
