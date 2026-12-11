package cl.duoc.lightleak.controller;

import java.io.IOException;
import java.util.Locale;

import cl.duoc.lightleak.dao.PersistenciaException;
import cl.duoc.lightleak.dao.ProductoDAOMySQL;
import cl.duoc.lightleak.model.Artista;
import cl.duoc.lightleak.model.Casette;
import cl.duoc.lightleak.model.Cd;
import cl.duoc.lightleak.model.Estado;
import cl.duoc.lightleak.model.FormatoVinilo;
import cl.duoc.lightleak.model.Genero;
import cl.duoc.lightleak.model.Producto;
import cl.duoc.lightleak.model.Vinilo;
import cl.duoc.lightleak.repository.ProductoRepository;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class MainController {

    private static final String VISTA_DETALLE = "/cl/duoc/lightleak/view/detalle-view.fxml";
    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    private final ProductoRepository repositorio = new ProductoRepository(new ProductoDAOMySQL());

    private final ObservableList<Producto> productosTabla = FXCollections.observableArrayList();

    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtSku;
    @FXML private TextField txtNombreAlbum;
    @FXML private ComboBox<Estado> cbEstado;
    @FXML private TextField txtArtista;
    @FXML private TextField txtGenero;
    @FXML private TextField txtAnio;
    @FXML private ComboBox<FormatoVinilo> cbFormato;
    @FXML private TextField txtColor;
    @FXML private Button btnRegistrar;
    @FXML private Button btnCancelar;
    @FXML private TextField txtBuscar;

    @FXML private TableView<Producto> tabla;
    @FXML private TableColumn<Producto, Integer> colSku;
    @FXML private TableColumn<Producto, String> colTipo;
    @FXML private TableColumn<Producto, String> colAlbum;
    @FXML private TableColumn<Producto, String> colFormato;
    @FXML private TableColumn<Producto, String> colArtista;
    @FXML private TableColumn<Producto, String> colGenero;
    @FXML private TableColumn<Producto, String> colColor;
    @FXML private TableColumn<Producto, Integer> colAnio;
    @FXML private TableColumn<Producto, String> colEstado;
    @FXML private TableColumn<Producto, String> colPrecio;

    @FXML private Label lblMensaje;

    private Producto enEdicion;

    @FXML
    private void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList(Vinilo.TIPO, Cd.TIPO, Casette.TIPO));
        cbTipo.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposPorTipo());
        cbEstado.setItems(FXCollections.observableArrayList(Estado.values()));
        cbFormato.setItems(FXCollections.observableArrayList(FormatoVinilo.values()));

        colSku.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getSku()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colAlbum.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombreAlbum()));
        colFormato.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue() instanceof Vinilo vinilo ? vinilo.getFormato().getEtiqueta() : "—"));
        colArtista.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getArtista().getNombre()));
        colGenero.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getGenero().getNombre()));
        colColor.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue() instanceof Vinilo vinilo ? vinilo.getColor() : "—"));
        colAnio.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getAnio()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado().getEtiqueta()));
        colPrecio.setCellValueFactory(c -> new SimpleStringProperty(formatearPrecio(c.getValue().calcularPrecio())));

        tabla.setItems(productosTabla);
        tabla.setPlaceholder(new Label("No hay productos para mostrar."));

        txtBuscar.textProperty().addListener((obs, anterior, actual) -> refrescarTabla());

        limpiarFormulario();
        cargarInventario();
    }

    @FXML
    private void onRegistrar() {
        Producto producto;
        try {
            producto = crearDesdeFormulario();
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            return;
        }

        try {
            if (enEdicion == null) {
                repositorio.agregar(producto);
                refrescarTabla();
                limpiarFormulario();
                mostrarExito(describir(producto) + " registrado. Precio: "
                        + formatearPrecio(producto.calcularPrecio()) + ".");
            } else {
                producto.setSku(enEdicion.getSku());
                repositorio.actualizar(producto);
                refrescarTabla();
                limpiarFormulario();
                mostrarExito(describir(producto) + " actualizado. Precio: "
                        + formatearPrecio(producto.calcularPrecio()) + ".");
            }
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onEditar() {
        Producto seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un producto de la tabla para editar.");
            return;
        }
        enEdicion = seleccionado;
        cbTipo.setValue(seleccionado.getTipo());
        cbTipo.setDisable(true);
        txtSku.setText(String.valueOf(seleccionado.getSku()));
        txtNombreAlbum.setText(seleccionado.getNombreAlbum());
        cbEstado.setValue(seleccionado.getEstado());
        txtArtista.setText(seleccionado.getArtista().getNombre());
        txtGenero.setText(seleccionado.getGenero().getNombre());
        txtAnio.setText(String.valueOf(seleccionado.getAnio()));
        if (seleccionado instanceof Vinilo vinilo) {
            cbFormato.setValue(vinilo.getFormato());
            txtColor.setText(vinilo.getColor());
        }
        btnRegistrar.setText("Guardar cambios");
        btnCancelar.setDisable(false);
        txtNombreAlbum.requestFocus();
        mostrarInfo("Editando " + describir(seleccionado)
                + ". Modifica los datos y presiona Guardar cambios.");
    }

    @FXML
    private void onCancelar() {
        limpiarFormulario();
        mostrarInfo("Edición cancelada.");
    }

    @FXML
    private void onEliminar() {
        Producto seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un producto de la tabla para eliminar.");
            return;
        }
        try {
            repositorio.eliminar(seleccionado.getSku());
            if (enEdicion != null && enEdicion.getSku() == seleccionado.getSku()) {
                limpiarFormulario();
            }
            refrescarTabla();
            mostrarExito(describir(seleccionado) + " eliminado correctamente.");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onVerDetalle() {
        Producto seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un producto de la tabla para ver su detalle.");
            return;
        }
        try {
            FXMLLoader loader = new FXMLLoader(MainController.class.getResource(VISTA_DETALLE));
            Parent raiz = loader.load();

            DetalleController detalle = loader.getController();
            detalle.setProducto(seleccionado);   

            Stage ventana = new Stage();
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.initOwner(tabla.getScene().getWindow());
            ventana.setTitle("Detalle del producto");
            ventana.setScene(new Scene(raiz));
            ventana.showAndWait();
        } catch (IOException e) {
            mostrarError("No se pudo abrir la ventana de detalle: " + e.getMessage());
        }
    }

    private void cargarInventario() {
        try {
            repositorio.cargar();
        } catch (PersistenciaException e) {
            mostrarError("Error al leer la información: " + e.getMessage());
        }
        refrescarTabla();
    }

    private void refrescarTabla() {
        productosTabla.setAll(repositorio.buscar(txtBuscar.getText()));
    }

    private Producto crearDesdeFormulario() {
        String tipo = cbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Selecciona el producto (Vinilo, CD o Casette).");
        }

        String nombreAlbum = txtNombreAlbum.getText();
        if (nombreAlbum == null || nombreAlbum.isBlank()) {
            throw new IllegalArgumentException("Ingresa el nombre del álbum.");
        }

        Estado estado = cbEstado.getValue();
        if (estado == null) {
            throw new IllegalArgumentException("Selecciona el estado (Nuevo o Usado).");
        }
        String nombreArtista = txtArtista.getText();

        if (nombreArtista == null || nombreArtista.isBlank()) {
            throw new IllegalArgumentException(
                "Debes ingresar el nombre del artista para registrar el álbum."
            );
        }

        String nombreGenero = txtGenero.getText();

        if (nombreGenero == null || nombreGenero.isBlank()) {
            throw new IllegalArgumentException(
                "Debes ingresar el género musical del álbum."
            );
        }

        Artista artista = new Artista(nombreArtista);
        Genero genero = new Genero(nombreGenero);

        int anio = leerEntero(
            txtAnio.getText(),
            "El año de publicación debe ser un número entero válido. Ejemplo: 1998."
        );

        if (Vinilo.TIPO.equals(tipo)) {
            FormatoVinilo formato = cbFormato.getValue();
            if (formato == null) {
                throw new IllegalArgumentException("Selecciona el formato del vinilo (LP o EP).");
            }
            return new Vinilo(nombreAlbum, artista, genero, anio, estado, formato, txtColor.getText());
        }
        if (Cd.TIPO.equals(tipo)) {
            return new Cd(nombreAlbum, artista, genero, anio, estado);
        }
        return new Casette(nombreAlbum, artista, genero, anio, estado);
    }

    private int leerEntero(String texto, String mensajeError) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private void actualizarCamposPorTipo() {
        boolean hayTipo = cbTipo.getValue() != null;
        boolean esVinilo = Vinilo.TIPO.equals(cbTipo.getValue());
        txtNombreAlbum.setDisable(!hayTipo);
        cbEstado.setDisable(!hayTipo);
        txtArtista.setDisable(!hayTipo);
        txtGenero.setDisable(!hayTipo);
        txtAnio.setDisable(!hayTipo);
        cbFormato.setDisable(!esVinilo);
        txtColor.setDisable(!esVinilo);
    }

    private void limpiarFormulario() {
        enEdicion = null;
        cbTipo.setDisable(false);
        cbTipo.setValue(null);
        txtSku.setText("Automático");
        cbEstado.setValue(null);
        txtNombreAlbum.clear();
        txtArtista.clear();
        txtGenero.clear();
        txtAnio.clear();
        cbFormato.setValue(null);
        txtColor.clear();
        btnRegistrar.setText("Registrar");
        btnCancelar.setDisable(true);
        actualizarCamposPorTipo();
        tabla.getSelectionModel().clearSelection();
    }

    private String describir(Producto producto) {
        return producto.getNombreAlbum() + " — " + producto.getTipo() + " SKU " + producto.getSku();
    }

    private String formatearPrecio(double precio) {
        return String.format(LOCALE_CL, "$%,.0f", precio);
    }

    private void mostrarExito(String mensaje) {
        mostrarMensaje(mensaje, "#eef5ec", "#a9cfa1", "#1e4620");
    }

    private void mostrarInfo(String mensaje) {
        mostrarMensaje(mensaje, "#eef3f8", "#a8c1d9", "#1f3a56");
    }

    private void mostrarError(String mensaje) {
        mostrarMensaje(mensaje, "#fbeeee", "#e0a3a3", "#8a1f1f");
    }

    private void mostrarMensaje(String mensaje, String fondo, String borde, String texto) {
        lblMensaje.setStyle("-fx-padding: 8 10 8 10; -fx-background-color: " + fondo
                + "; -fx-border-color: " + borde + "; -fx-text-fill: " + texto + ";");
        lblMensaje.setText(mensaje);
    }
}
