package cl.duoc.lightleak.model;


public class Genero {

    private int id;
    private String nombre;

    public Genero(String nombre) {
        this(0, nombre);
    }

    public Genero(int id, String nombre) {
        setId(id);
        setNombre(nombre);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("El identificador del género no puede ser negativo.");
        }
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El género no puede estar vacío.");
        }
        if (nombre.trim().length() > 50) {
            throw new IllegalArgumentException("El género no puede superar los 50 caracteres.");
        }
        this.nombre = nombre.trim();
    }

    @Override
    public String toString() {
        return nombre;
    }
}
