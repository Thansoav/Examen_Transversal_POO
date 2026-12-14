package cl.dulcepastel.dulce_pastel.dao;

import cl.dulcepastel.dulce_pastel.model.NegocioException;
import cl.dulcepastel.dulce_pastel.model.Producto;

import java.util.List;

public interface ProductoDAO {


    List<Producto> obtenerTodos() throws NegocioException;
    void insertar(Producto producto) throws NegocioException;
    void actualizar(Producto producto) throws NegocioException;
    void eliminar(int codigo) throws NegocioException;


}
