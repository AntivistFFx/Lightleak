package cl.duoc.lightleak.model;

public class Artista {

    private int id;
    private String nombre;

    public Artista(String nombre) {
        this(0, nombre);
    }

    public Artista(int id, String nombre) {
        setId(id);
        setNombre(nombre);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("El identificador del artista no puede ser negativo.");
        }
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El artista no puede estar vacío.");
        }
        if (nombre.trim().length() > 80) {
            throw new IllegalArgumentException("El artista no puede superar los 80 caracteres.");
        }
        this.nombre = nombre.trim();
    }

    @Override
    public String toString() {
        return nombre;
    }
}
