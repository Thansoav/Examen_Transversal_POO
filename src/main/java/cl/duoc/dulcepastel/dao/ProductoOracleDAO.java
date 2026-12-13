package cl.duoc.dulcepastel.dao;

import cl.duoc.dulcepastel.conexion.ConexionBD;
import cl.duoc.dulcepastel.model.CajaCupcakes;
import cl.duoc.dulcepastel.model.Cliente;
import cl.duoc.dulcepastel.model.EstadoPedido;
import cl.duoc.dulcepastel.model.NegocioException;
import cl.duoc.dulcepastel.model.Producto;
import cl.duoc.dulcepastel.model.Torta;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProductoOracleDAO implements ProductoDAO {

    @Override
    public List<Producto> listarTodos() throws NegocioException {
        List<Producto> lista = new ArrayList<>();
        String sql = "SELECT codigo, tipo_producto, descripcion, dedicatoria, sin_azucar, estado, "
                + "rut_cliente, nombre_cliente, telefono_cliente, cantidad_porciones, sabor_bizcocho, "
                + "cantidad_unidades, tipo_cobertura "
                + "FROM productos";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(mapearProducto(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw new NegocioException("Error al listar los productos desde la base de datos: " + e.getMessage());
        }
    }

    @Override
    public Producto buscarPorCodigo(String codigo) throws NegocioException {
        String sql = "SELECT codigo, tipo_producto, descripcion, dedicatoria, sin_azucar, estado, "
                + "rut_cliente, nombre_cliente, telefono_cliente, cantidad_porciones, sabor_bizcocho, "
                + "cantidad_unidades, tipo_cobertura "
                + "FROM productos WHERE codigo = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearProducto(rs);
                }
                return null;
            }
        } catch (SQLException e) {
            throw new NegocioException("Error al buscar el producto por código: " + e.getMessage());
        }
    }

    @Override
    public void insertar(Producto producto) throws NegocioException {
        String sql = "INSERT INTO productos (codigo, tipo_producto, descripcion, dedicatoria, sin_azucar, estado, "
                + "rut_cliente, nombre_cliente, telefono_cliente, cantidad_porciones, sabor_bizcocho, "
                + "cantidad_unidades, tipo_cobertura) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            rellenarParametrosInsertUpdate(ps, producto);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new NegocioException("Error al insertar el producto: " + e.getMessage());
        }
    }

    @Override
    public void actualizar(Producto producto) throws NegocioException {
        String sql = "UPDATE productos SET tipo_producto = ?, descripcion = ?, dedicatoria = ?, "
                + "sin_azucar = ?, estado = ?, rut_cliente = ?, nombre_cliente = ?, telefono_cliente = ?, "
                + "cantidad_porciones = ?, sabor_bizcocho = ?, cantidad_unidades = ?, tipo_cobertura = ? "
                + "WHERE codigo = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, (producto instanceof Torta) ? "TORTA" : "CAJA_CUPCAKES");
            ps.setString(2, producto.getDescripcion());
            ps.setString(3, producto.getDedicatoria());
            ps.setInt(4, producto.isSinAzucar() ? 1 : 0);
            ps.setString(5, producto.getEstado().name());
            ps.setString(6, producto.getCliente().getRut());
            ps.setString(7, producto.getCliente().getNombreCompleto());
            ps.setString(8, producto.getCliente().getTelefono());

            if (producto instanceof Torta torta) {
                ps.setInt(9, torta.getCantidadPorciones());
                ps.setString(10, torta.getSaborBizcocho());
                ps.setNull(11, java.sql.Types.INTEGER);
                ps.setNull(12, java.sql.Types.VARCHAR);
            } else if (producto instanceof CajaCupcakes caja) {
                ps.setNull(9, java.sql.Types.INTEGER);
                ps.setNull(10, java.sql.Types.VARCHAR);
                ps.setInt(11, caja.getCantidadUnidades());
                ps.setString(12, caja.getTipoCobertura());
            } else {
                throw new NegocioException("Tipo de producto no soportado para actualizar.");
            }

            ps.setString(13, producto.getCodigo());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new NegocioException("Error al actualizar el producto: " + e.getMessage());
        }
    }

    @Override
    public void eliminar(String codigo) throws NegocioException {
        String sql = "DELETE FROM productos WHERE codigo = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, codigo);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new NegocioException("Error al eliminar el producto: " + e.getMessage());
        }
    }

    private void rellenarParametrosInsertUpdate(PreparedStatement ps, Producto producto)
            throws SQLException, NegocioException {
        ps.setString(1, producto.getCodigo());
        ps.setString(2, (producto instanceof Torta) ? "TORTA" : "CAJA_CUPCAKES");
        ps.setString(3, producto.getDescripcion());
        ps.setString(4, producto.getDedicatoria());
        ps.setInt(5, producto.isSinAzucar() ? 1 : 0);
        ps.setString(6, producto.getEstado().name());
        ps.setString(7, producto.getCliente().getRut());
        ps.setString(8, producto.getCliente().getNombreCompleto());
        ps.setString(9, producto.getCliente().getTelefono());

        if (producto instanceof Torta torta) {
            ps.setInt(10, torta.getCantidadPorciones());
            ps.setString(11, torta.getSaborBizcocho());
            ps.setNull(12, java.sql.Types.INTEGER);
            ps.setNull(13, java.sql.Types.VARCHAR);
        } else if (producto instanceof CajaCupcakes caja) {
            ps.setNull(10, java.sql.Types.INTEGER);
            ps.setNull(11, java.sql.Types.VARCHAR);
            ps.setInt(12, caja.getCantidadUnidades());
            ps.setString(13, caja.getTipoCobertura());
        } else {
            throw new NegocioException("Tipo de producto no soportado para insertar.");
        }
    }

    private Producto mapearProducto(ResultSet rs) throws SQLException, NegocioException {
        Cliente cliente = new Cliente(
                rs.getString("rut_cliente"),
                rs.getString("nombre_cliente"),
                rs.getString("telefono_cliente")
        );

        String tipo = rs.getString("tipo_producto");
        String codigo = rs.getString("codigo");
        String descripcion = rs.getString("descripcion");
        String dedicatoria = rs.getString("dedicatoria");
        boolean sinAzucar = rs.getInt("sin_azucar") == 1;
        EstadoPedido estado = EstadoPedido.valueOf(rs.getString("estado"));

        Producto producto;
        if ("TORTA".equalsIgnoreCase(tipo)) {
            producto = new Torta(
                    codigo,
                    descripcion,
                    dedicatoria,
                    sinAzucar,
                    cliente,
                    rs.getInt("cantidad_porciones"),
                    rs.getString("sabor_bizcocho")
            );
        } else if ("CAJA_CUPCAKES".equalsIgnoreCase(tipo)) {
            producto = new CajaCupcakes(
                    codigo,
                    descripcion,
                    dedicatoria,
                    sinAzucar,
                    cliente,
                    rs.getInt("cantidad_unidades"),
                    rs.getString("tipo_cobertura")
            );
        } else {
            throw new NegocioException("Tipo de producto desconocido en la base de datos: " + tipo);
        }

        producto.setEstado(estado);
        return producto;
    }
}
