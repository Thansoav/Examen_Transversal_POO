package cl.duoc.dulcepastel.dao;

import cl.duoc.dulcepastel.model.NegocioException;
import cl.duoc.dulcepastel.model.Producto;
import java.util.List;

public interface ProductoDAO {

    List<Producto> listarTodos() throws NegocioException;

    Producto buscarPorCodigo(String codigo) throws NegocioException;

    void insertar(Producto producto) throws NegocioException;

    void actualizar(Producto producto) throws NegocioException;

    void eliminar(String codigo) throws NegocioException;
}
