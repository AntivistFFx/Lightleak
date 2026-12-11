package cl.duoc.lightleak.model;

public enum FormatoVinilo {

    LP("LP", "Long Play"),
    EP("EP", "Extended Play");

    private final String etiqueta;
    private final String descripcion;

    FormatoVinilo(String etiqueta, String descripcion) {
        this.etiqueta = etiqueta;
        this.descripcion = descripcion;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public String getDescripcion() {
        return descripcion;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
