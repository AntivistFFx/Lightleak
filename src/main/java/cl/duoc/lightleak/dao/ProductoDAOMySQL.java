package cl.duoc.lightleak.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import cl.duoc.lightleak.conexion.ConexionBD;
import cl.duoc.lightleak.model.Artista;
import cl.duoc.lightleak.model.Casette;
import cl.duoc.lightleak.model.Cd;
import cl.duoc.lightleak.model.Estado;
import cl.duoc.lightleak.model.FormatoVinilo;
import cl.duoc.lightleak.model.Genero;
import cl.duoc.lightleak.model.Producto;
import cl.duoc.lightleak.model.Vinilo;


public class ProductoDAOMySQL implements ProductoDAO {

    private static final int ID_TIPO_VINILO = 1;
    private static final int ID_TIPO_CD = 2;
    private static final int ID_TIPO_CASETTE = 3;

    private static final String SQL_SELECT_TODOS =
            "SELECT p.sku, p.id_tipo, p.nombre_album, p.anio, p.estado, "
            + "a.id_artista, a.nombre AS artista, g.id_genero, g.nombre AS genero, "
            + "v.formato, v.color "
            + "FROM producto p "
            + "JOIN artista a ON a.id_artista = p.id_artista "
            + "JOIN genero g ON g.id_genero = p.id_genero "
            + "LEFT JOIN vinilo v ON v.sku = p.sku "
            + "ORDER BY p.sku";

    private static final String SQL_SELECT_ARTISTA = "SELECT id_artista FROM artista WHERE nombre = ?";
    private static final String SQL_INSERT_ARTISTA = "INSERT INTO artista (nombre) VALUES (?)";
    private static final String SQL_SELECT_GENERO = "SELECT id_genero FROM genero WHERE nombre = ?";
    private static final String SQL_INSERT_GENERO = "INSERT INTO genero (nombre) VALUES (?)";

    private static final String SQL_INSERT_PRODUCTO =
            "INSERT INTO producto (id_tipo, nombre_album, id_artista, id_genero, anio, estado) VALUES (?, ?, ?, ?, ?, ?)";
    private static final String SQL_INSERT_VINILO =
            "INSERT INTO vinilo (sku, formato, color) VALUES (?, ?, ?)";

    private static final String SQL_UPDATE_PRODUCTO =
            "UPDATE producto SET nombre_album = ?, id_artista = ?, id_genero = ?, anio = ?, estado = ? WHERE sku = ?";
    private static final String SQL_UPDATE_VINILO =
            "UPDATE vinilo SET formato = ?, color = ? WHERE sku = ?";

    private static final String SQL_DELETE = "DELETE FROM producto WHERE sku = ?";



    @Override
    public List<Producto> obtenerTodos() throws PersistenciaException {
        List<Producto> lista = new ArrayList<>();
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_SELECT_TODOS);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(mapearFila(rs));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudieron leer los productos: " + e.getMessage(), e);
        } catch (IllegalArgumentException e) {
            throw new PersistenciaException("Hay datos inválidos en la base de datos: " + e.getMessage(), e);
        }
        return lista;
    }

    private Producto mapearFila(ResultSet rs) throws SQLException {
        Artista artista = new Artista(rs.getInt("id_artista"), rs.getString("artista"));
        Genero genero = new Genero(rs.getInt("id_genero"), rs.getString("genero"));
        int anio = rs.getInt("anio");
        Estado estado = Estado.valueOf(rs.getString("estado"));
        int idTipo = rs.getInt("id_tipo");

        String nombreAlbum = rs.getString("nombre_album");
        Producto producto;
        if (idTipo == ID_TIPO_VINILO) {
            producto = new Vinilo(nombreAlbum, artista, genero, anio, estado,
                    FormatoVinilo.valueOf(rs.getString("formato")), rs.getString("color"));
        } else if (idTipo == ID_TIPO_CD) {
            producto = new Cd(nombreAlbum, artista, genero, anio, estado);
        } else if (idTipo == ID_TIPO_CASETTE) {
            producto = new Casette(nombreAlbum, artista, genero, anio, estado);
        } else {
            throw new IllegalArgumentException("Tipo de producto desconocido: " + idTipo);
        }
        producto.setSku(rs.getInt("sku"));
        return producto;
    }

    @Override
    public void insertar(Producto producto) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection()) {
            con.setAutoCommit(false);
            try {
                int idArtista = obtenerOCrearId(con, SQL_SELECT_ARTISTA, SQL_INSERT_ARTISTA,
                        producto.getArtista().getNombre());
                int idGenero = obtenerOCrearId(con, SQL_SELECT_GENERO, SQL_INSERT_GENERO,
                        producto.getGenero().getNombre());

                int sku;
                try (PreparedStatement ps = con.prepareStatement(SQL_INSERT_PRODUCTO, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, idTipo(producto));
                    ps.setString(2, producto.getNombreAlbum());
                    ps.setInt(3, idArtista);
                    ps.setInt(4, idGenero);
                    ps.setInt(5, producto.getAnio());
                    ps.setString(6, producto.getEstado().name());
                    if (ps.executeUpdate() != 1) {
                        throw new SQLException("La inserción del producto no afectó exactamente una fila.");
                    }
                    try (ResultSet claves = ps.getGeneratedKeys()) {
                        if (!claves.next()) {
                            throw new SQLException("La base de datos no entregó el SKU generado.");
                        }
                        sku = claves.getInt(1);
                    }
                }

                if (producto instanceof Vinilo vinilo) {
                    try (PreparedStatement ps = con.prepareStatement(SQL_INSERT_VINILO)) {
                        ps.setInt(1, sku);
                        ps.setString(2, vinilo.getFormato().name());
                        ps.setString(3, vinilo.getColor());
                        if (ps.executeUpdate() != 1) {
                            throw new SQLException("La inserción de los datos del vinilo no afectó exactamente una fila.");
                        }
                    }
                }

                con.commit();
                producto.setSku(sku);
                producto.getArtista().setId(idArtista);
                producto.getGenero().setId(idGenero);
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo insertar el producto: " + e.getMessage(), e);
        }
    }

    @Override
    public void actualizar(Producto producto) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection()) {
            con.setAutoCommit(false);
            try {
                int idArtista = obtenerOCrearId(con, SQL_SELECT_ARTISTA, SQL_INSERT_ARTISTA,
                        producto.getArtista().getNombre());
                int idGenero = obtenerOCrearId(con, SQL_SELECT_GENERO, SQL_INSERT_GENERO,
                        producto.getGenero().getNombre());

                try (PreparedStatement ps = con.prepareStatement(SQL_UPDATE_PRODUCTO)) {
                    ps.setString(1, producto.getNombreAlbum());
                    ps.setInt(2, idArtista);
                    ps.setInt(3, idGenero);
                    ps.setInt(4, producto.getAnio());
                    ps.setString(5, producto.getEstado().name());
                    ps.setInt(6, producto.getSku());
                    if (ps.executeUpdate() != 1) {
                        throw new SQLException("No se encontró el producto con SKU " + producto.getSku() + ".");
                    }
                }

                if (producto instanceof Vinilo vinilo) {
                    try (PreparedStatement ps = con.prepareStatement(SQL_UPDATE_VINILO)) {
                        ps.setString(1, vinilo.getFormato().name());
                        ps.setString(2, vinilo.getColor());
                        ps.setInt(3, producto.getSku());
                        if (ps.executeUpdate() != 1) {
                            throw new SQLException("No se encontraron los datos del vinilo con SKU " + producto.getSku() + ".");
                        }
                    }
                }

                con.commit();
                producto.getArtista().setId(idArtista);
                producto.getGenero().setId(idGenero);
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo actualizar el producto: " + e.getMessage(), e);
        }
    }

    @Override
    public void eliminar(int sku) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_DELETE)) {

            ps.setInt(1, sku);
            if (ps.executeUpdate() != 1) {
                throw new PersistenciaException("No se encontró el producto con SKU " + sku + " para eliminar.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo eliminar el producto: " + e.getMessage(), e);
        }
    }

    private int idTipo(Producto producto) throws SQLException {
        if (producto instanceof Vinilo) {
            return ID_TIPO_VINILO;
        }
        if (producto instanceof Cd) {
            return ID_TIPO_CD;
        }
        if (producto instanceof Casette) {
            return ID_TIPO_CASETTE;
        }
        throw new SQLException("Tipo de producto no soportado.");
    }

    private int obtenerOCrearId(Connection con, String sqlSelect, String sqlInsert, String nombre) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(sqlSelect)) {
            ps.setString(1, nombre);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        try (PreparedStatement ps = con.prepareStatement(sqlInsert, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, nombre);
            ps.executeUpdate();
            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    return claves.getInt(1);
                }
            }
        }
        throw new SQLException("No se pudo crear el registro \"" + nombre + "\".");
    }
}
