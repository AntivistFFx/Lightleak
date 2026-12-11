package cl.duoc.lightleak.model;


public class Casette extends Producto {

    public static final String TIPO = "Casette";
    private static final double PRECIO_BASE = 12500;

    public Casette(String nombreAlbum, Artista artista, Genero genero, int anio, Estado estado) {
        super(nombreAlbum, artista, genero, anio, estado);
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double getPrecioBase() {
        return PRECIO_BASE;
    }
}
