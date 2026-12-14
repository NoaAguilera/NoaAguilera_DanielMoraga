package org.example.rentagames.controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import org.example.rentagames.dao.ArriendoArchivoDAO;
import org.example.rentagames.dao.ArriendoDAO;
import org.example.rentagames.dao.JuegoArchivoDAO;
import org.example.rentagames.dao.JuegoDAO;
import org.example.rentagames.dao.SocioArchivoDAO;
import org.example.rentagames.dao.SocioDAO;
import org.example.rentagames.dao.ValidacionException;
import org.example.rentagames.model.Arriendo;
import org.example.rentagames.model.Juego;
import org.example.rentagames.model.Socio;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class ArriendoController {

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd-MM-uuuu");
    private static final String TEXTO_PENDIENTE = "Pendiente";

    private static final String TEXTO_ARRENDAR = "Arrendar";
    private static final String TEXTO_GUARDAR = "Guardar cambios";

    private Arriendo arriendoEnEdicion;

    @FXML
    private ComboBox<Socio> cmbSocio;
    @FXML
    private ComboBox<Juego> cmbJuego;
    @FXML
    private TextField txtDias;
    @FXML
    private DatePicker dpFechaInicio;
    @FXML
    private DatePicker dpFechaDevolucion;

    @FXML
    private Button btnArrendar;
    @FXML
    private Button btnDevolucion;

    @FXML
    private Button btnCancelar;



    @FXML
    private TableView<Arriendo> tblArriendos;
    @FXML
    private TableColumn<Arriendo, String> colSocio;
    @FXML
    private TableColumn<Arriendo, String> colJuego;
    @FXML
    private TableColumn<Arriendo, String> colDias;
    @FXML
    private TableColumn<Arriendo, String> colPrevista;
    @FXML
    private TableColumn<Arriendo, String> colReal;
    @FXML
    private TableColumn<Arriendo, String> colCosto;
    @FXML
    private TableColumn<Arriendo, String> colMulta;

    @FXML
    private Label lblError;

    private final ObservableList<Arriendo> arriendos = FXCollections.observableArrayList();
    private final ObservableList<Socio> socios = FXCollections.observableArrayList();
    private final ObservableList<Juego> juegosDisponibles = FXCollections.observableArrayList();

    private final ArriendoDAO dao = new ArriendoArchivoDAO();
    private final SocioDAO socioDao = new SocioArchivoDAO();
    private final JuegoDAO juegoDao = new JuegoArchivoDAO();

    @FXML
    private void initialize() {
        cmbSocio.setItems(socios);
        cmbJuego.setItems(juegosDisponibles);
        configurarTabla();
        recargarOpciones();
        limpiarFormulario();
        cargarArriendos();
    }

    private void configurarTabla() {
        colSocio.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getSocio().getNombreCompleto()));
        colJuego.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getJuego().getTitulo()));
        colDias.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getDias())));
        colPrevista.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getFechaDevolucionPrevista()));
        colReal.setCellValueFactory(d -> new SimpleStringProperty(obtenerFechaReal(d.getValue())));
        colCosto.setCellValueFactory(d -> new SimpleStringProperty("$" + (int) d.getValue().calcularCosto()));
        colMulta.setCellValueFactory(d -> new SimpleStringProperty("$" + (int) d.getValue().calcularMulta()));
        tblArriendos.setItems(arriendos);
        tblArriendos.getSelectionModel().selectedItemProperty()
                .addListener((observable, anterior, actual) -> actualizarCampoDevolucion());
    }

    private void actualizarCampoDevolucion() {
        Arriendo seleccionado = tblArriendos.getSelectionModel().getSelectedItem();
        boolean habilitado = seleccionado != null && seleccionado.getFechaDevolucionReal() == null;
        dpFechaDevolucion.setDisable(!habilitado);
        if (!habilitado) {
            dpFechaDevolucion.setValue(null);
        }
    }

    @FXML
    private void seleccionarSocio() {
        mostrarMensaje("");
    }

    @FXML
    private void seleccionarJuego() {
        Juego juego = cmbJuego.getValue();
        if (juego == null) {
            mostrarMensaje("");
            return;
        }
        mostrarMensaje("Tarifa diaria: $" + (int) juego.calcularTarifaDiaria());
    }

    @FXML
    private void ingresarDias() {
        arrendarJuego();
    }

    @FXML
    private void seleccionarFechaInicio() {
        mostrarMensaje("");
    }

    @FXML
    private void arrendarJuego() {
        if (arriendoEnEdicion != null) {
            guardarEdicion();
            return;
        }
        try {
            Arriendo arriendo = crearArriendoDesdeFormulario();
            dao.insertarArriendo(arriendo);

            Juego juego = arriendo.getJuego();
            juego.cambiarEstadoArrendado();
            juegoDao.actualizarJuego(juego);

            limpiarFormulario();
            if (recargarOpciones() && recargarTabla()) {
                mostrarMensaje(juego.getCodigo() + " arrendado a " + arriendo.getSocio().getNombreCompleto()
                        + ". Costo: $" + (int) arriendo.calcularCosto()
                        + ". Devolución prevista: " + arriendo.getFechaDevolucionPrevista() + ".");
            }
        } catch (ValidacionException e) {
            mostrarMensaje(e.getMessage());
        }
    }

    @FXML
    private void registrarDevolucion() {
        Arriendo seleccionado = tblArriendos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarMensaje("Debe seleccionar un arriendo de la tabla para registrar la devolución.");
            return;
        }
        if (seleccionado.getFechaDevolucionReal() != null) {
            mostrarMensaje("Este arriendo ya tiene registrada su devolución.");
            return;
        }

        try {
            seleccionado.setFechaDevolucionReal(formatearFecha(leerFechaDevolucion()));
            dao.actualizarArriendo(seleccionado);

            Juego juego = seleccionado.getJuego();
            juego.setEstado(Juego.ESTADO_DISPONIBLE);
            juegoDao.actualizarJuego(juego);

            limpiarFormulario();
            if (recargarOpciones() && recargarTabla()) {
                mostrarMensaje("Devolución de " + juego.getCodigo() + " registrada. Costo: $"
                        + (int) seleccionado.calcularCosto() + ". Multa: $" + (int) seleccionado.calcularMulta() + ".");
            }
        } catch (ValidacionException e) {
            recargarTabla();
            mostrarMensaje(e.getMessage());
        }
    }

    @FXML
    private void editarArriendo() {
        Arriendo seleccionado = tblArriendos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarMensaje("Debe seleccionar un arriendo de la tabla para editarlo.");
            return;
        }

        arriendoEnEdicion = seleccionado;

        // Busca el socio y el juego en las listas de los combos (por id) para poder seleccionarlos
        Socio socioActual = null;
        for (Socio s : socios) {
            if (s.getId() == seleccionado.getSocio().getId()) {
                socioActual = s;
            }
        }

        // Si el juego sigue arrendado no está en la lista de disponibles, así que se agrega
        Juego juegoActual = null;
        for (Juego j : juegosDisponibles) {
            if (j.getId() == seleccionado.getJuego().getId()) {
                juegoActual = j;
            }
        }
        if (juegoActual == null) {
            juegoActual = seleccionado.getJuego();
            juegosDisponibles.add(juegoActual);
        }

        cmbSocio.setValue(socioActual);
        cmbJuego.setValue(juegoActual);
        txtDias.setText(String.valueOf(seleccionado.getDias()));
        dpFechaInicio.setValue(LocalDate.parse(seleccionado.getFechaInicio(), FORMATO));

        btnArrendar.setText(TEXTO_GUARDAR);
        btnCancelar.setDisable(false);
        mostrarMensaje("Editando el arriendo de " + seleccionado.getJuego().getCodigo() + ".");
    }

    private void guardarEdicion() {
        try {
            Juego juegoAnterior = arriendoEnEdicion.getJuego();
            Juego juegoNuevo = cmbJuego.getValue();
            boolean cambioJuego = juegoNuevo != null && juegoNuevo.getId() != juegoAnterior.getId();
            boolean pendiente = arriendoEnEdicion.getFechaDevolucionReal() == null;

            if (cambioJuego && !Juego.ESTADO_DISPONIBLE.equals(juegoNuevo.getEstado())) {
                throw new ValidacionException("El juego seleccionado no está disponible.");
            }

            Arriendo editado = new Arriendo(arriendoEnEdicion.getId(),
                    cmbSocio.getValue(),
                    juegoNuevo,
                    leerDias(),
                    formatearFecha(dpFechaInicio.getValue()),
                    arriendoEnEdicion.getFechaDevolucionReal());

            dao.actualizarArriendo(editado);


            if (cambioJuego && pendiente) {
                juegoAnterior.setEstado(Juego.ESTADO_DISPONIBLE);
                juegoDao.actualizarJuego(juegoAnterior);
                juegoNuevo.cambiarEstadoArrendado();
                juegoDao.actualizarJuego(juegoNuevo);
            }

            limpiarFormulario();
            if (recargarOpciones() && recargarTabla()) {
                mostrarMensaje("Arriendo de " + editado.getJuego().getCodigo() + " actualizado correctamente.");
            }
        } catch (ValidacionException e) {
            mostrarMensaje(e.getMessage());
        }
    }

    @FXML
    private void cancelarEdicion() {
        limpiarFormulario();
        recargarOpciones();
        mostrarMensaje("Edición cancelada.");
    }

    @FXML
    private void eliminarArriendo() {
        Arriendo seleccionado = tblArriendos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarMensaje("Debe seleccionar un arriendo de la tabla para eliminarlo.");
            return;
        }

        try {
            dao.eliminarArriendo(seleccionado.getId());
            if (seleccionado.getFechaDevolucionReal() == null) {
                Juego juego = seleccionado.getJuego();
                juego.setEstado(Juego.ESTADO_DISPONIBLE);
                juegoDao.actualizarJuego(juego);
            }
        } catch (ValidacionException e) {
            mostrarMensaje(e.getMessage());
            return;
        }

        limpiarFormulario();
        if (recargarOpciones() && recargarTabla()) {
            mostrarMensaje("Arriendo de " + seleccionado.getJuego().getCodigo() + " eliminado.");
        }
    }

    @FXML
    private void abrirVentanaJuegos() {
        abrirVentana("VentanaJuegos.fxml", "Juegos");
    }

    @FXML
    private void abrirVentanaSocios() {
        abrirVentana("VentanaSocios.fxml", "Socios");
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

    private void cargarArriendos() {
        if (recargarTabla()) {
            if (arriendos.isEmpty()) {
                mostrarMensaje("No hay arriendos registrados.");
            } else {
                mostrarMensaje(arriendos.size() + " arriendo(s) cargado(s).");
            }
        }
    }

    private boolean recargarTabla() {
        try {
            arriendos.setAll(dao.obtenerTodosArriendos());
            return true;
        } catch (ValidacionException e) {
            arriendos.clear();
            mostrarMensaje(e.getMessage());
            return false;
        }
    }

    private boolean recargarOpciones() {
        try {
            socios.setAll(socioDao.obtenerTodosSocios());
            List<Juego> disponibles = new ArrayList<>();
            for (Juego juego : juegoDao.obtenerTodosJuegos()) {
                if (Juego.ESTADO_DISPONIBLE.equals(juego.getEstado())) {
                    disponibles.add(juego);
                }
            }
            juegosDisponibles.setAll(disponibles);
            return true;
        } catch (ValidacionException e) {
            socios.clear();
            juegosDisponibles.clear();
            mostrarMensaje(e.getMessage());
            return false;
        }
    }

    private Arriendo crearArriendoDesdeFormulario() {
        Arriendo arriendo = new Arriendo();
        arriendo.setSocio(cmbSocio.getValue());
        arriendo.setJuego(cmbJuego.getValue());
        if (!Juego.ESTADO_DISPONIBLE.equals(arriendo.getJuego().getEstado())) {
            throw new ValidacionException("El juego seleccionado no está disponible.");
        }
        arriendo.setDias(leerDias());
        arriendo.setFechaInicio(formatearFecha(dpFechaInicio.getValue()));
        return arriendo;
    }

    private int leerDias() {
        try {
            return Integer.parseInt(txtDias.getText().trim());
        } catch (NumberFormatException e) {
            throw new ValidacionException("Días: debe ingresar un número entero.");
        }
    }

    private LocalDate leerFechaDevolucion() {
        LocalDate fecha = dpFechaDevolucion.getValue();
        if (fecha == null) {
            throw new ValidacionException("Debe seleccionar la fecha de devolución real.");
        }
        return fecha;
    }

    private String formatearFecha(LocalDate fecha) {
        if (fecha == null) {
            return null;
        }
        return fecha.format(FORMATO);
    }

    private String obtenerFechaReal(Arriendo arriendo) {
        if (arriendo.getFechaDevolucionReal() == null) {
            return TEXTO_PENDIENTE;
        }
        return arriendo.getFechaDevolucionReal();
    }

    private void limpiarFormulario() {
        cmbSocio.setValue(null);
        cmbJuego.setValue(null);
        txtDias.clear();
        dpFechaInicio.setValue(null);
        dpFechaDevolucion.setValue(null);
        tblArriendos.getSelectionModel().clearSelection();
        actualizarCampoDevolucion();
    }

    private void mostrarMensaje(String mensaje) {
        lblError.setText(mensaje);
    }
}