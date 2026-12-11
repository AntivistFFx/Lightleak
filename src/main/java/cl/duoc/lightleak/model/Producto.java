package cl.duoc.lightleak.model;


public abstract class Producto implements Valorizable {

    public static final String ARTISTA_CON_DESCUENTO = "Bring Me The Horizon";
    public static final double DESCUENTO_USADO = 0.25;
    public static final double DESCUENTO_ARTISTA = 0.10;

    private static final int ANIO_MINIMO = 1900;
    private static final int ANIO_MAXIMO = 2100;

    private int sku;
    private String nombreAlbum;
    private Artista artista;
    private Genero genero;
    private int anio;
    private Estado estado;

    protected Producto(String nombreAlbum, Artista artista, Genero genero, int anio, Estado estado) {
        setNombreAlbum(nombreAlbum);
        setArtista(artista);
        setGenero(genero);
        setAnio(anio);
        setEstado(estado);
    }

    public int getSku() {
        return sku;
    }

    public void setSku(int sku) {
        if (sku < 0) {
            throw new IllegalArgumentException("El SKU no puede ser negativo.");
        }
        this.sku = sku;
    }

    public String getNombreAlbum() {
        return nombreAlbum;
    }

    public void setNombreAlbum(String nombreAlbum) {
        if (nombreAlbum == null || nombreAlbum.isBlank()) {
            throw new IllegalArgumentException("El nombre del álbum es obligatorio.");
        }
        String nombre = nombreAlbum.trim();
        if (nombre.length() > 150) {
            throw new IllegalArgumentException("El nombre del álbum no puede superar los 150 caracteres.");
        }
        this.nombreAlbum = nombre;
    }

    public Artista getArtista() {
        return artista;
    }

    public void setArtista(Artista artista) {
        if (artista == null) {
            throw new IllegalArgumentException("El artista es obligatorio.");
        }
        this.artista = artista;
    }

    public Genero getGenero() {
        return genero;
    }

    public void setGenero(Genero genero) {
        if (genero == null) {
            throw new IllegalArgumentException("El género es obligatorio.");
        }
        this.genero = genero;
    }

    public int getAnio() {
        return anio;
    }

    public void setAnio(int anio) {
        if (anio < ANIO_MINIMO || anio > ANIO_MAXIMO) {
            throw new IllegalArgumentException("El año debe estar entre " + ANIO_MINIMO + " y " + ANIO_MAXIMO + ".");
        }
        this.anio = anio;
    }

    public Estado getEstado() {
        return estado;
    }

    public void setEstado(Estado estado) {
        if (estado == null) {
            throw new IllegalArgumentException("El estado es obligatorio.");
        }
        this.estado = estado;
    }

    public abstract String getTipo();

    public abstract double getPrecioBase();

    public double getDescuentoPorEstado() {
        return estado == Estado.USADO ? DESCUENTO_USADO : 0;
    }

    public double getDescuentoPorArtista() {
        return ARTISTA_CON_DESCUENTO.equalsIgnoreCase(artista.getNombre()) ? DESCUENTO_ARTISTA : 0;
    }

    @Override
    public double calcularPrecio() {
        double precio = getPrecioBase()
                * (1 - getDescuentoPorEstado())
                * (1 - getDescuentoPorArtista());
        return Math.round(precio);
    }
}
