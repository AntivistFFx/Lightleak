package cl.duoc.lightleak.controller;

import java.util.Locale;

import cl.duoc.lightleak.model.Producto;
import cl.duoc.lightleak.model.Vinilo;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;


public class DetalleController {

    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    @FXML private Label lblTitulo;
    @FXML private Label lblSku;
    @FXML private Label lblAlbum;
    @FXML private Label lblTipo;
    @FXML private Label lblArtista;
    @FXML private Label lblGenero;
    @FXML private Label lblAnio;
    @FXML private Label lblEstado;
    @FXML private Label lblFormato;
    @FXML private Label lblColor;
    @FXML private Label lblPrecioBase;
    @FXML private Label lblDescuentoEstado;
    @FXML private Label lblDescuentoArtista;
    @FXML private Label lblPrecioFinal;
    @FXML private Button btnCerrar;

    public void setProducto(Producto producto) {
        lblTitulo.setText(producto.getNombreAlbum());
        lblSku.setText(String.valueOf(producto.getSku()));
        lblAlbum.setText(producto.getNombreAlbum());
        lblTipo.setText(producto.getTipo());
        lblArtista.setText(producto.getArtista().getNombre());
        lblGenero.setText(producto.getGenero().getNombre());
        lblAnio.setText(String.valueOf(producto.getAnio()));
        lblEstado.setText(producto.getEstado().getEtiqueta());

        if (producto instanceof Vinilo vinilo) {
            lblFormato.setText(vinilo.getFormato().getEtiqueta() + " (" + vinilo.getFormato().getDescripcion() + ")");
            lblColor.setText(vinilo.getColor());
        } else {
            lblFormato.setText("—");
            lblColor.setText("—");
        }

        lblPrecioBase.setText(formatearPrecio(producto.getPrecioBase()));
        lblDescuentoEstado.setText(formatearDescuento(producto.getDescuentoPorEstado(), "producto usado"));
        lblDescuentoArtista.setText(formatearDescuento(producto.getDescuentoPorArtista(), Producto.ARTISTA_CON_DESCUENTO));
        lblPrecioFinal.setText(formatearPrecio(producto.calcularPrecio()));
    }

    @FXML
    private void onCerrar() {
        Stage ventana = (Stage) btnCerrar.getScene().getWindow();
        ventana.close();
    }

    private String formatearPrecio(double precio) {
        return String.format(LOCALE_CL, "$%,.0f", precio);
    }

    private String formatearDescuento(double descuento, String motivo) {
        if (descuento <= 0) {
            return "Sin descuento";
        }
        return String.format(LOCALE_CL, "-%.0f%% (%s)", descuento * 100, motivo);
    }
}
