package cl.duoc.lightleak.repository;

import java.util.ArrayList;
import java.util.List;
import java.util.ListIterator;
import java.util.Optional;

import cl.duoc.lightleak.dao.PersistenciaException;
import cl.duoc.lightleak.dao.ProductoDAO;
import cl.duoc.lightleak.model.Producto;
import cl.duoc.lightleak.model.Vinilo;

public class ProductoRepository {

    private final ProductoDAO dao;
    private final List<Producto> productos = new ArrayList<>();

    public ProductoRepository(ProductoDAO dao) {
        this.dao = dao;
    }


    public void cargar() throws PersistenciaException {
        List<Producto> almacenados = dao.obtenerTodos();
        productos.clear();
        productos.addAll(almacenados);
    }

    public List<Producto> listar() {
        return new ArrayList<>(productos);
    }

    public int cantidad() {
        return productos.size();
    }

    public void agregar(Producto producto) throws PersistenciaException {
        dao.insertar(producto);
        productos.add(producto);
    }

    public void actualizar(Producto producto) throws PersistenciaException {
        if (buscar(producto.getSku()).isEmpty()) {
            throw new PersistenciaException("El producto con SKU " + producto.getSku() + " no está en el inventario.");
        }
        dao.actualizar(producto);
        ListIterator<Producto> iterador = productos.listIterator();
        while (iterador.hasNext()) {
            if (iterador.next().getSku() == producto.getSku()) {
                iterador.set(producto);
                return;
            }
        }
    }

    public void eliminar(int sku) throws PersistenciaException {
        dao.eliminar(sku);
        productos.removeIf(producto -> producto.getSku() == sku);
    }

    public Optional<Producto> buscar(int sku) {
        for (Producto producto : productos) {
            if (producto.getSku() == sku) {
                return Optional.of(producto);
            }
        }
        return Optional.empty();
    }

    public List<Producto> buscar(String criterio) {
        String texto = criterio == null ? "" : criterio.trim().toLowerCase();
        if (texto.isEmpty()) {
            return listar();
        }
        List<Producto> resultado = new ArrayList<>();
        for (Producto producto : productos) {
            if (coincide(producto, texto)) {
                resultado.add(producto);
            }
        }
        return resultado;
    }

    private boolean coincide(Producto producto, String texto) {
        return String.valueOf(producto.getSku()).equals(texto)
                || producto.getTipo().toLowerCase().contains(texto)
                || producto.getNombreAlbum().toLowerCase().contains(texto)
                || producto.getArtista().getNombre().toLowerCase().contains(texto)
                || producto.getGenero().getNombre().toLowerCase().contains(texto)
                || String.valueOf(producto.getAnio()).contains(texto)
                || producto.getEstado().getEtiqueta().toLowerCase().contains(texto)
                || (producto instanceof Vinilo vinilo
                        && (vinilo.getFormato().getEtiqueta().toLowerCase().contains(texto)
                        || vinilo.getColor().toLowerCase().contains(texto)));
    }
}
