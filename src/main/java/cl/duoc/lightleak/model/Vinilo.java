package cl.duoc.lightleak.model;

public class Vinilo extends Producto {

    public static final String TIPO = "Vinilo";
    private static final double PRECIO_BASE = 42500;

    private FormatoVinilo formato;
    private String color;

    public Vinilo(String nombreAlbum, Artista artista, Genero genero, int anio, Estado estado, FormatoVinilo formato, String color) {
        super(nombreAlbum, artista, genero, anio, estado);
        setFormato(formato);
        setColor(color);
    }

    public FormatoVinilo getFormato() {
        return formato;
    }

    public void setFormato(FormatoVinilo formato) {
        if (formato == null) {
            throw new IllegalArgumentException("El formato (LP o EP) es obligatorio.");
        }
        this.formato = formato;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        if (color == null || color.isBlank()) {
            throw new IllegalArgumentException("El color del vinilo no puede estar vacío.");
        }
        if (color.trim().length() > 40) {
            throw new IllegalArgumentException("El color no puede superar los 40 caracteres.");
        }
        this.color = color.trim();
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
