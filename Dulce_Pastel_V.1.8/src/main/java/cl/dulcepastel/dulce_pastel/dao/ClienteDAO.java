package cl.dulcepastel.dulce_pastel.dao;

import cl.dulcepastel.dulce_pastel.model.Cliente;
import cl.dulcepastel.dulce_pastel.model.NegocioException;

import java.util.List;

public interface ClienteDAO {

    Cliente buscarPorRut(String rut) throws NegocioException;
    void insertar(Cliente cliente) throws NegocioException;
    List<Cliente> obtenerTodos() throws NegocioException;
}
