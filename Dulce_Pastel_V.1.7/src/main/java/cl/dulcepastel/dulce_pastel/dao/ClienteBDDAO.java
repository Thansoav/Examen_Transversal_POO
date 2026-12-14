package cl.dulcepastel.dulce_pastel.dao;

import cl.dulcepastel.dulce_pastel.config.ConexionBD;
import cl.dulcepastel.dulce_pastel.model.Cliente;
import cl.dulcepastel.dulce_pastel.model.NegocioException;
import oracle.jdbc.proxy.annotation.Pre;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClienteBDDAO implements ClienteDAO {


    @Override
    public Cliente buscarPorRut(String rut) throws NegocioException {
        String sql = "SELECT RUT, NOMBRE COMPLETO, TELEFONO FROM CLIENTE WHERE UPPER(RUT) = UPPER(?)";

        try(Connection conn = ConexionBD.conectar();
            PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, rut);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return  new Cliente(rs.getString("RUT"), rs.getString("NOMBRE"), rs.getString("TELEFONO"));
                }
                return null;
            }

        }catch (SQLException ex){
            throw new NegocioException(ex.getMessage());
        }


    }

    @Override
    public void insertar(Cliente cliente) throws NegocioException {
        String sql = "INSERT INTO CLIENTE (RUT, NOMBRE_COMPLETO, TELEFONO) VALUES (?, ?, ?)";

        try(Connection conn = ConexionBD.conectar();
            PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombreCompleto());
            ps.setString(3, cliente.getTelefono());
            ps.executeUpdate();

        } catch (SQLException ex) {
            throw new NegocioException(ex.getMessage());
        }

    }

    @Override
    public List<Cliente> obtenerTodos() throws NegocioException {
        List<Cliente> lista = new ArrayList<>();

        String sql = "SELECT RUT, NOMBRE_COMPLETO, TELEFONO FROM CLIENTE ORDER BY NOMBRE_COMPLETO";

        try(Connection conn = ConexionBD.conectar();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Cliente cliente = new Cliente(
                        rs.getString("RUT"), rs.getString("NOMBRE_COMPLETO"), rs.getString("TElEFONO"));
                lista.add(cliente);



            }
            return lista;


        }catch (SQLException ex){
            throw new NegocioException(ex.getMessage());
        }

    }
}
