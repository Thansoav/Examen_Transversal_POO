package cl.dulcepastel.dulce_pastel.dao;

import cl.dulcepastel.dulce_pastel.config.ConexionBD;
import cl.dulcepastel.dulce_pastel.model.*;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProductoBDDAO implements ProductoDAO {
    @Override
    public List<Producto> obtenerTodos() throws NegocioException {

        List<Producto> lista = new ArrayList<>();
        String sql = "SELECT p.CODIGO, p.TIPO_PRODUCTO, p.DESCRIPCION, p.DEDICATORIA, " +
                "p.SIN_AZUCAR, p.ESTADO, p.CANTIDAD_PORCIONES, p.SABOR_BIZCOCHO, " +
                "p.CANTIDAD_UNIDADES, p.TIPO_COBERTURA, " +
                "c.RUT, c.NOMBRE_COMPLETO, c.TELEFONO " +
                "FROM PRODUCTO p " +
                "JOIN CLIENTE c ON p.RUT_CLIENTE = c.RUT " +
                "ORDER BY p.CODIGO";

        try(Connection conn = ConexionBD.conectar();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Cliente cliente = new Cliente(
                        rs.getString("RUT"),
                        rs.getString("NOMBRE_COMPLETO"),
                        rs.getString("TELEFONO")
                );

                int codigio = rs.getInt("CODIGO");
                String tipoProducto = rs.getString("TIPO_PRODUCTO");
                String descripcion = rs.getString("DESCRIPCION");
                String dedicatoria  = rs.getString("DEDICATORIA");
                if (dedicatoria == null) {
                    dedicatoria = "";
                }
                boolean sinAzucar = rs.getInt("SIN_AZUCAR") == 1;

                String estadoTexto = rs.getString("ESTADO");
                EstadoPedido estado = EstadoPedido.RECIBIDO;
                if ("En horno".equalsIgnoreCase(estadoTexto)) {
                    estado = EstadoPedido.EN_HORNO;
                } else if ("Listo para la entrega".equalsIgnoreCase(estadoTexto)) {
                    estado = EstadoPedido.LISTO_PARA_LA_ENTREGA;
                } else if ("Entregado".equalsIgnoreCase(estadoTexto)) {
                    estado = EstadoPedido.ENTREGADO;
                }
                if ("TORTA".equalsIgnoreCase(tipoProducto)) {
                    Torta torta = new Torta(codigio, descripcion,dedicatoria,sinAzucar, cliente,
                            rs.getInt("CANTIDAD_PORCIONES"),
                            rs.getString("SABOR_BIZCOCHO"));
                    torta.setEstado(estado);
                    lista.add(torta);


                } else if ("CUPCAKES".equalsIgnoreCase(tipoProducto)) {
                    CajaCupcakes cajaCupcakes = new CajaCupcakes(codigio, descripcion, dedicatoria, sinAzucar, cliente,
                            rs.getInt("CANTIDAD_UNIDADES"),
                            rs.getString("TIPO_COBERTURA"));
                    cajaCupcakes.setEstado(estado);
                    lista.add(cajaCupcakes);
                } else {
                    throw new NegocioException("Tipo de producto no encontrado");

                }
            }
            return lista;


        } catch (SQLException ex) {
            throw new NegocioException(ex.getMessage());
        }


    }

    @Override
    public void insertar(Producto producto) throws NegocioException {

        String sql = "INSERT INTO PRODUCTO (CODIGO, TIPO_PRODUCTO, DESCRIPCION, DEDICATORIA, " +
                "SIN_AZUCAR, ESTADO, PRECIO_TOTAL, HORAS_ANTICIPACION, " +
                "CANTIDAD_PORCIONES, SABOR_BIZCOCHO, CANTIDAD_UNIDADES, TIPO_COBERTURA, RUT_CLIENTE) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try(Connection conn = ConexionBD.conectar();
            PreparedStatement ps = conn.prepareStatement(sql);) {

            ps.setInt(1, producto.getCodigo());
            ps.setString(3, producto.getDescripcion());
            ps.setString(4, producto.getDedicatoria());

            if (producto.isSinAzucar()){
                ps.setInt(5, 1);
            } else {
                ps.setInt(5, 0);
            }

            EstadoPedido estado = producto.getEstado();
            if (estado == EstadoPedido.EN_HORNO) {
                ps.setString(6, "En horno");
            } else if (estado == EstadoPedido.LISTO_PARA_LA_ENTREGA) {
                ps.setString(6, "Listo para la entrega");
            } else if (estado == EstadoPedido.ENTREGADO) {
                ps.setString(6, "Entregado");
            } else {
                ps.setString(6, "Recibido");
            }

            ps.setDouble(7,producto.calcularPrecioTotal());
            ps.setInt(8, producto.calcularHorasAnticipacion());

            if (producto instanceof Torta){
                Torta torta = (Torta) producto;
                ps.setString(2, "TORTA");
                ps.setInt(9, torta.getCantidadPorciones());
                ps.setString(10, torta.getSaborBizcocho());
                ps.setObject(11, null);
                ps.setString(12, null);
            } else if (producto instanceof CajaCupcakes){
                CajaCupcakes cajaCupcakes = (CajaCupcakes) producto;
                ps.setString(2, "CUPCAKES");
                ps.setObject(9, null);
                ps.setString(10, null);
                ps.setInt(11, cajaCupcakes.getCantidadUnidades());
                ps.setString(12, cajaCupcakes.getTipoCobertura());

            } else {
                throw new NegocioException("Tipo de producto no encontrado");
            }

            ps.setString(13, producto.getCliente().getRut());
            ps.executeUpdate();


        } catch (SQLException ex) {
            throw new NegocioException(ex.getMessage());
        }

    }

    @Override
    public void actualizar(Producto producto) throws NegocioException {
        String sql = "UPDATE PRODUCTO SET TIPO_PRODUCTO = ?, DESCRIPCION = ?, DEDICATORIA = ?, " +
                "SIN_AZUCAR = ?, ESTADO = ?, PRECIO_TOTAL = ?, HORAS_ANTICIPACION = ?, " +
                "CANTIDAD_PORCIONES = ?, SABOR_BIZCOCHO = ?, CANTIDAD_UNIDADES = ?, " +
                "TIPO_COBERTURA = ?, RUT_CLIENTE = ? " +
                "WHERE CODIGO = ?";

        try(Connection conn = ConexionBD.conectar();
            PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(2, producto.getDescripcion());
            ps.setString(3, producto.getDedicatoria());

            if (producto.isSinAzucar()){
                ps.setInt(4, 1);
            } else  {
                ps.setInt(4, 0);
            }

            EstadoPedido estado = producto.getEstado();
            if (estado == EstadoPedido.EN_HORNO) {
                ps.setString(5, "En horno");
            } else if (estado == EstadoPedido.LISTO_PARA_LA_ENTREGA) {
                ps.setString(5, "Listo para la entrega");
            } else if (estado == EstadoPedido.ENTREGADO) {
                ps.setString(5, "Entregado");
            } else {
                ps.setString(5, "Recibido");
            }

            ps.setDouble(6, producto.calcularPrecioTotal());
            ps.setInt(7, producto.calcularHorasAnticipacion());

            if (producto instanceof Torta){
                Torta torta = (Torta) producto;
                ps.setString(1, "TORTA");
                ps.setInt(8, torta.getCantidadPorciones());
                ps.setString(9, torta.getSaborBizcocho());
                ps.setObject(10, null);
                ps.setString(11, null);
            } else if (producto instanceof CajaCupcakes){
                CajaCupcakes cajaCupcakes = (CajaCupcakes) producto;
                ps.setString(1, "CUPCAKES");
                ps.setObject(8, null);
                ps.setString(9, null);
                ps.setInt(10, cajaCupcakes.getCantidadUnidades());
                ps.setString(11, cajaCupcakes.getTipoCobertura());

            } else {
                throw new NegocioException("Tipo de producto no encontrado");
            }
            ps.setString(12, producto.getCliente().getRut());
            ps.setInt(13, producto.getCodigo());
            ps.executeUpdate();

        }catch (SQLException ex) {
            throw new NegocioException(ex.getMessage());
        }

    }

    @Override
    public void eliminar(int codigo) throws NegocioException {

        String sql = "DELETE FROM PRODUCTO WHERE CODIGO = ?";

        try(Connection conn = ConexionBD.conectar();
            PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, codigo);
            ps.executeUpdate();


        } catch (SQLException ex) {
            throw new NegocioException(ex.getMessage());
        }

    }
}
