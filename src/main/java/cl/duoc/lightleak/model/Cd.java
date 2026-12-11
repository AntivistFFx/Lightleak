package cl.duoc.lightleak.model;


public class Cd extends Producto {

    public static final String TIPO = "CD";
    private static final double PRECIO_BASE = 22500;

    public Cd(String nombreAlbum, Artista artista, Genero genero, int anio, Estado estado) {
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
