package org.example.videocentral.controller;

import java.io.IOException;
import java.util.List;
import java.util.Locale;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.example.videocentral.model.*;
import org.example.videocentral.dao.PersistenciaException;
import org.example.videocentral.repository.ConsolaRepository;

public class MainController {
    private final ConsolaRepository repository;
    private Consola seleccionada;
    private boolean guardada;
    private Cliente clienteEnEdicion;

    @FXML private TableView<Consola> tabla;
    @FXML private TableColumn<Consola, String> colCodigo;
    @FXML private TableColumn<Consola, String> colTipo;
    @FXML private TableColumn<Consola, String> colCliente;
    @FXML private TableColumn<Consola, String> colEstado;
    @FXML private TableColumn<Consola, String> colPrecio;
    @FXML private Label lblTituloCliente;
    @FXML private Button btnGuardarCliente;
    @FXML private TextField txtBusqueda;
    @FXML private Label lblMensaje;

    @FXML private TextField txtCodigo;
    @FXML private TextField txtMarca;
    @FXML private TextField txtModelo;
    @FXML private TextField txtAnio;
    @FXML private TextField txtCapacidad;
    @FXML private TextField txtRut;
    @FXML private TextField txtNombreCliente;
    @FXML private TextField txtCorreo;
    @FXML private TextField txtTelefono;
    @FXML private ComboBox<String> cbTipo;
    @FXML private ComboBox<String> cbEstado;
    @FXML private ComboBox<String> cbFormato;
    @FXML private ComboBox<Cliente> cbCliente;
    @FXML private CheckBox chkGarantia;
    @FXML private CheckBox chkOriginal;
    @FXML private CheckBox chkAccesorios;
    @FXML private Label lblMensajeFormulario;

    public MainController() {
        this(new ConsolaRepository());
    }

    private MainController(ConsolaRepository repository) {
        this.repository = repository;
    }

    @FXML
    private void initialize() {
        if (cbEstado != null) {
            cbEstado.getItems().setAll(Consola.ESTADOS);
        }
        if (tabla != null) {
            prepararTabla();
        } else if (cbTipo != null) {
            cbTipo.getItems().addAll(Retro.TIPO, NuevaGeneracion.TIPO);
            cbFormato.getItems().addAll("Cartucho", "Disco");
            cbEstado.valueProperty().addListener((campo, anterior, actual) -> {
                boolean arrendada = "Arrendada".equals(actual);
                cbCliente.setDisable(!arrendada);
                cbCliente.setPromptText(arrendada ? "Cliente registrado" : "");
                if (!arrendada) {
                    cbCliente.setValue(null);
                }
            });
            cbEstado.setValue("Registrada");
            cbTipo.setValue(Retro.TIPO);
            cambiarTipo();
        }
    }

    private List<Consola> todasLasConsolas = List.of();
    private final ObservableList<Consola> consolas = FXCollections.observableArrayList();

    private void prepararTabla() {
        colCodigo.setCellValueFactory(fila -> new SimpleStringProperty(fila.getValue().getCodigo()));
        colTipo.setCellValueFactory(fila -> new SimpleStringProperty(fila.getValue().getTipo()));
        colCliente.setCellValueFactory(fila -> new SimpleStringProperty(java.util.Objects.toString(fila.getValue().getCliente(), "")));
        colEstado.setCellValueFactory(fila -> new SimpleStringProperty(fila.getValue().getEstado()));
        colPrecio.setCellValueFactory(fila -> new SimpleStringProperty("$" + fila.getValue().calcularPrecioPorHora()));

        tabla.setItems(consolas);
        txtBusqueda.textProperty().addListener((campo, anterior, actual) -> filtrarConsolas());
        cargarTabla("");
    }

    private void filtrarConsolas() {
        String texto = txtBusqueda.getText().trim().toLowerCase(Locale.ROOT);
        consolas.clear();
        for (Consola consola : todasLasConsolas) {
            String codigoConsola = consola.getCodigo().toLowerCase(Locale.ROOT);
            String datosCliente = java.util.Objects.toString(consola.getCliente(), "").toLowerCase(Locale.ROOT);
            if (codigoConsola.contains(texto) || datosCliente.contains(texto)) {
                consolas.add(consola);
            }
        }
    }

    private void cargarTabla(String resultado) {
        try {
            todasLasConsolas = repository.listarConsolas();
            filtrarConsolas();
            lblMensaje.setText(resultado);
        } catch (PersistenciaException e) {
            lblMensaje.setText((resultado + " " + e.getMessage() + " Revisa la conexión con MySQL.").trim());
        }
    }

    @FXML
    private void nueva() {
        abrirFormulario(null);
    }

    @FXML
    private void nuevoCliente() {
        abrirFormularioCliente(false);
    }

    @FXML
    private void editarCliente() {
        abrirFormularioCliente(true);
    }

    private void cargarCliente(Cliente actual) {
        clienteEnEdicion = actual;
        txtRut.setText(actual.getRut());
        txtNombreCliente.setText(actual.getNombreCompleto());
        txtCorreo.setText(actual.getCorreo());
        txtTelefono.setText(actual.getTelefono());
    }

    private void abrirFormularioCliente(boolean editar) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(
                    "/org/example/videocentral/view/formulario-cliente.fxml"));
            MainController formulario = new MainController(repository);
            loader.setControllerFactory(clase -> formulario);
            Scene escena = new Scene(loader.load());
            if (editar) {
                List<Cliente> clientes = repository.listarClientes();
                if (clientes.isEmpty()) {
                    lblMensaje.setText("Todavía no hay clientes registrados.");
                    return;
                }
                formulario.lblTituloCliente.setVisible(false);
                formulario.cbCliente.setVisible(true);
                formulario.cbCliente.getItems().setAll(clientes);
                formulario.txtRut.setEditable(false);
                formulario.btnGuardarCliente.disableProperty().bind(formulario.cbCliente.valueProperty().isNull());
                formulario.cbCliente.valueProperty().addListener((campo, anterior, actual) -> {
                    if (actual != null) {
                        formulario.cargarCliente(actual);
                    }
                });
                formulario.cbCliente.getSelectionModel().selectFirst();
                Consola consola = tabla.getSelectionModel().getSelectedItem();
                if (consola != null && consola.getCliente() != null) {
                    for (Cliente actual : clientes) {
                        if (actual.getRut().equals(consola.getCliente().getRut())) {
                            formulario.cbCliente.setValue(actual);
                            break;
                        }
                    }
                }
            }
            mostrarVentana(escena, editar ? "Editar cliente" : "Registrar cliente");
            if (formulario.guardada) {
                cargarTabla("Cliente guardado.");
            }
        } catch (IOException | PersistenciaException e) {
            lblMensaje.setText("No se pudo abrir el formulario de cliente. " + e.getMessage());
        }
    }

    @FXML
    private void editar() {
        Consola consola = tabla.getSelectionModel().getSelectedItem();
        if (consola == null) {
            lblMensaje.setText("Selecciona una consola para editar.");
            return;
        }
        abrirFormulario(consola);
    }

    private void abrirFormulario(Consola consola) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(
                    "/org/example/videocentral/view/formulario-consola.fxml"));
            MainController formulario = new MainController(repository);
            loader.setControllerFactory(clase -> formulario);
            Scene escena = new Scene(loader.load());
            formulario.cbCliente.getItems().setAll(repository.listarClientes());
            if (consola != null) {
                formulario.cargarConsola(consola);
                if ("Arrendada".equals(consola.getEstado()) && consola.getCliente() != null) {
                    for (Cliente registrado : formulario.cbCliente.getItems()) {
                        if (registrado.getRut().equals(consola.getCliente().getRut())) {
                            formulario.cbCliente.setValue(registrado);
                            break;
                        }
                    }
                }
            }
            mostrarVentana(escena, consola == null ? "Registrar consola" : "Editar consola");
            if (formulario.guardada) {
                cargarTabla("Consola guardada.");
            }
        } catch (IOException | PersistenciaException e) {
            lblMensaje.setText("No se pudo abrir el formulario. " + e.getMessage());
        }
    }

    private void mostrarVentana(Scene escena, String titulo) {
        Stage ventana = new Stage();
        ventana.initOwner(tabla.getScene().getWindow());
        ventana.initModality(Modality.WINDOW_MODAL);
        ventana.setTitle(titulo);
        ventana.setScene(escena);
        ventana.showAndWait();
    }

    private Cliente leerCliente() {
        String rutIngresado = txtRut.getText().trim();
        if (clienteEnEdicion == null && !Cliente.soloDigitos(rutIngresado)) {
            throw new IllegalArgumentException("El RUT debe contener solo números.");
        }
        return new Cliente(rutIngresado, txtNombreCliente.getText(), txtCorreo.getText(), txtTelefono.getText());
    }

    @FXML
    private void guardarCliente() {
        try {
            Cliente datos = leerCliente();
            if (clienteEnEdicion == null) {
                repository.agregarCliente(datos);
            } else {
                repository.editarCliente(datos);
            }
            guardada = true;
            cerrar();
        } catch (IllegalArgumentException | PersistenciaException e) {
            lblMensajeFormulario.setText(e.getMessage());
        }
    }

    private void cargarConsola(Consola consola) {
        seleccionada = consola;
        txtCodigo.setText(consola.getCodigo());
        txtCodigo.setEditable(false);
        txtMarca.setText(consola.getMarca());
        txtModelo.setText(consola.getModelo());
        txtAnio.setText(String.valueOf(consola.getAnioAdquisicion()));
        chkGarantia.setSelected(consola.getTieneGarantia());
        cbTipo.setValue(consola.getTipo());
        cbEstado.setValue(consola.getEstado());
        if (consola instanceof Retro) {
            Retro retro = (Retro) consola;
            cbFormato.setValue(retro.getFormatoJuego());
            chkOriginal.setSelected(retro.getEsOriginal());
        } else if (consola instanceof NuevaGeneracion) {
            NuevaGeneracion nueva = (NuevaGeneracion) consola;
            txtCapacidad.setText(String.valueOf(nueva.getCapacidadAlmacenamiento()));
            chkAccesorios.setSelected(nueva.getConAccesorios());
        }
        cambiarTipo();
    }

    @FXML
    private void cambiarTipo() {
        boolean retro = Retro.TIPO.equals(cbTipo.getValue());
        cbFormato.setDisable(!retro);
        chkOriginal.setDisable(!retro);
        txtCapacidad.setDisable(retro);
        chkAccesorios.setDisable(retro);
    }

    @FXML
    private void guardar() {
        try {
            int anioIngresado = leerEntero(txtAnio, "año de adquisición");

            Consola consola;
            if (Retro.TIPO.equals(cbTipo.getValue())) {
                consola = new Retro(txtCodigo.getText(), txtMarca.getText(), txtModelo.getText(), anioIngresado,
                        chkGarantia.isSelected(), cbCliente.getValue(), cbFormato.getValue(), chkOriginal.isSelected());
            } else {
                consola = new NuevaGeneracion(txtCodigo.getText(), txtMarca.getText(), txtModelo.getText(), anioIngresado,
                        chkGarantia.isSelected(), cbCliente.getValue(), chkAccesorios.isSelected(), leerEntero(txtCapacidad, "almacenamiento"));
            }
            consola.setEstado(cbEstado.getValue());
            if (seleccionada == null) {
                repository.agregar(consola);
            } else {
                repository.editar(consola);
            }
            guardada = true;
            cerrar();
        } catch (IllegalArgumentException | PersistenciaException e) {
            lblMensajeFormulario.setText(e.getMessage());
        }
    }

    private int leerEntero(TextField campo, String nombre) {
        try {
            return Integer.parseInt(campo.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Ingresa un número entero para el " + nombre + ".");
        }
    }

    @FXML
    private void cerrar() {
        ((Stage) lblMensajeFormulario.getScene().getWindow()).close();
    }

    @FXML
    private void eliminar() {
        Consola consola = tabla.getSelectionModel().getSelectedItem();
        if (consola == null) {
            lblMensaje.setText("Selecciona una consola para eliminar.");
            return;
        }
        Alert aviso = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Eliminar la consola " + consola.getCodigo() + "?", ButtonType.YES, ButtonType.NO);
        aviso.setHeaderText(null);
        aviso.initOwner(tabla.getScene().getWindow());
        if (aviso.showAndWait().orElse(ButtonType.NO) == ButtonType.YES) {
            try {
                repository.eliminar(consola);
                cargarTabla("Consola eliminada.");
            } catch (PersistenciaException e) {
                lblMensaje.setText(e.getMessage());
            }
        }
    }
}
