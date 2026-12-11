package cl.duoc.lightleak.dao;

import java.util.List;

import cl.duoc.lightleak.model.Producto;

public interface ProductoDAO {

    /**
     * @return todos los productos almacenados, cada uno como objeto de su tipo
     *         (Vinilo, Cd o Casette), con todos sus datos y su SKU.
     */
    List<Producto> obtenerTodos() throws PersistenciaException;

    /**
     * Guarda un producto nuevo con todos sus datos, incluidos los propios de su tipo.
     * El SKU lo genera la base de datos y se asigna al objeto recibido.
     */
    void insertar(Producto producto) throws PersistenciaException;

    /**
     * Modifica todos los datos del producto que tiene el mismo SKU.
     */
    void actualizar(Producto producto) throws PersistenciaException;

    /**
     * Elimina el producto con el SKU indicado.
     */
    void eliminar(int sku) throws PersistenciaException;
}
