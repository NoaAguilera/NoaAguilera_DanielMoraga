package org.example.rentagames.controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import org.example.rentagames.dao.SocioArchivoDAO;
import org.example.rentagames.dao.SocioDAO;
import org.example.rentagames.dao.ValidacionException;
import org.example.rentagames.model.Socio;

import java.io.IOException;

public class SocioController {

    private static final String TEXTO_REGISTRAR = "Registrar";
    private static final String TEXTO_GUARDAR = "Guardar cambios";

    @FXML
    private TextField txtRut;
    @FXML
    private TextField txtNombre;
    @FXML
    private TextField txtTelefono;

    @FXML
    private Button btnRegistrar;
    @FXML
    private Button btnEditar;
    @FXML
    private Button btnCancelar;
    @FXML
    private Button btnEliminar;

    @FXML
    private TableView<Socio> tblSocios;
    @FXML
    private TableColumn<Socio, String> colRut;
    @FXML
    private TableColumn<Socio, String> colNombre;
    @FXML
    private TableColumn<Socio, String> colTelefono;

    @FXML
    private Label lblError;

    private final ObservableList<Socio> socios = FXCollections.observableArrayList();

    private final SocioDAO dao = new SocioArchivoDAO();

    private Socio socioEnEdicion;

    @FXML
    private void initialize() {
        configurarTabla();
        limpiarFormulario();
        cargarSocios();
    }

    private void configurarTabla() {
        colRut.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getRut()));
        colNombre.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNombreCompleto()));
        colTelefono.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getTelefono())));
        tblSocios.setItems(socios);
    }

    @FXML
    private void registrarSocio() {
        try {
            Socio socio = crearSocioDesdeFormulario();
            String accion;
            if (socioEnEdicion == null) {
                dao.insertarSocio(socio);
                accion = " registrado correctamente.";
            } else {
                dao.actualizarSocio(socio);
                accion = " actualizado correctamente.";
            }
            limpiarFormulario();
            if (recargarTabla()) {
                mostrarMensaje(socio.getNombreCompleto() + accion);
            }
        } catch (ValidacionException e) {
            mostrarMensaje(e.getMessage());
        }
    }

    @FXML
    private void editarSocio() {
        Socio seleccionado = tblSocios.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarMensaje("Debe seleccionar un socio de la tabla para editarlo.");
            return;
        }

        socioEnEdicion = seleccionado;
        txtRut.setText(seleccionado.getRut());
        txtNombre.setText(seleccionado.getNombreCompleto());
        txtTelefono.setText(String.valueOf(seleccionado.getTelefono()));
        btnRegistrar.setText(TEXTO_GUARDAR);
        btnCancelar.setDisable(false);
        mostrarMensaje("Editando a " + seleccionado.getNombreCompleto() + ".");
    }

    @FXML
    private void cancelarEdicion() {
        limpiarFormulario();
        mostrarMensaje("Edición cancelada.");
    }

    @FXML
    private void eliminarSocio() {
        Socio seleccionado = tblSocios.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarMensaje("Debe seleccionar un socio de la tabla para eliminarlo.");
            return;
        }

        try {
            dao.eliminarSocio(seleccionado.getId());
        } catch (ValidacionException e) {
            mostrarMensaje(e.getMessage());
            return;
        }

        limpiarFormulario();
        if (recargarTabla()) {
            mostrarMensaje(seleccionado.getNombreCompleto() + " eliminado.");
        }
    }

    @FXML
    private void abrirVentanaJuegos() {
        abrirVentana("VentanaJuegos.fxml", "Juegos");
    }

    @FXML
    private void abrirVentanaArriendos() {
        abrirVentana("VentanaArriendos.fxml", "Arriendos");
    }

    private void abrirVentana(String archivo, String titulo) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/example/rentagames/Views/" + archivo));
            Stage stage = new Stage();
            stage.setTitle(titulo);
            stage.setScene(new Scene(loader.load()));
            stage.show();
            Stage ventanaActual = (Stage) lblError.getScene().getWindow();
            ventanaActual.close();
        } catch (IOException e) {
            mostrarMensaje("No se pudo abrir la ventana de " + titulo + ".");
        }
    }

    private void cargarSocios() {
        if (recargarTabla()) {
            if (socios.isEmpty()) {
                mostrarMensaje("No hay socios registrados.");
            } else {
                mostrarMensaje(socios.size() + " socio(s) cargado(s).");
            }
        }
    }

    private boolean recargarTabla() {
        try {
            socios.setAll(dao.obtenerTodosSocios());
            return true;
        } catch (ValidacionException e) {
            socios.clear();
            mostrarMensaje(e.getMessage());
            return false;
        }
    }

    private Socio crearSocioDesdeFormulario() {
        int id;
        if (socioEnEdicion == null) {
            id = 0;
        } else {
            id = socioEnEdicion.getId();
        }
        String rut = txtRut.getText().trim().toUpperCase();
        validarRutNoRepetido(rut, id);
        return new Socio(id, rut, txtNombre.getText(), leerTelefono());
    }

    private void validarRutNoRepetido(String rut, int idActual) {
        for (Socio socio : socios) {
            if (socio.getId() != idActual && socio.getRut().equalsIgnoreCase(rut)) {
                throw new ValidacionException("Ya existe un socio con el RUT " + rut + ".");
            }
        }
    }

    private long leerTelefono() {
        try {
            return Long.parseLong(txtTelefono.getText().trim());
        } catch (NumberFormatException e) {
            throw new ValidacionException("Teléfono: debe ingresar solo números (ejemplo: 56912341234).");
        }
    }

    private void limpiarFormulario() {
        socioEnEdicion = null;
        txtRut.clear();
        txtNombre.clear();
        txtTelefono.clear();
        btnRegistrar.setText(TEXTO_REGISTRAR);
        btnCancelar.setDisable(true);
        tblSocios.getSelectionModel().clearSelection();
    }

    private void mostrarMensaje(String mensaje) {
        lblError.setText(mensaje);
    }
}