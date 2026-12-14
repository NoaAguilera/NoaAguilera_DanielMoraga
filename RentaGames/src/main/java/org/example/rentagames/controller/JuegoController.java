package org.example.rentagames.controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import org.example.rentagames.dao.JuegoArchivoDAO;
import org.example.rentagames.dao.JuegoDAO;
import org.example.rentagames.dao.ValidacionException;
import org.example.rentagames.model.Catalogo;
import org.example.rentagames.model.Clasico;
import org.example.rentagames.model.Estreno;
import org.example.rentagames.model.Juego;

import java.io.IOException;

public class JuegoController {

    private static final String TIPO_ESTRENO = "Estreno";
    private static final String TIPO_CATALOGO = "Catálogo";
    private static final String TIPO_CLASICO = "Clásico";
    private static final String TEXTO_REGISTRAR = "Registrar";
    private static final String TEXTO_GUARDAR = "Guardar cambios";
    private static final int LARGO_MAXIMO_CODIGO = 10;

    @FXML
    private ComboBox<String> cmbTipo;
    @FXML
    private TextField txtCodigo;
    @FXML
    private TextField txtTitulo;
    @FXML
    private ComboBox<String> cmbPlataforma;
    @FXML
    private ComboBox<String> cmbEstado;
    @FXML
    private ComboBox<String> cmbClasificacion;
    @FXML
    private ComboBox<String> cmbGenero;
    @FXML
    private TextField txtAnio;


    @FXML
    private CheckBox chEdicionDeluxe;
    @FXML
    private TextField txtSemanas;
    @FXML
    private CheckBox chIncluyeManual;
    @FXML
    private TextField txtMaxJugadores;
    @FXML
    private TextField txtAnios;
    @FXML
    private ComboBox<String> cmbRegion;

    @FXML
    private Button btnRegistrar;
    @FXML
    private Button btnCancelar;

    @FXML
    private TableView<Juego> tblJuegos;
    @FXML
    private TableColumn<Juego, String> colCodigo;
    @FXML
    private TableColumn<Juego, String> colTitulo;
    @FXML
    private TableColumn<Juego, String> colTipo;
    @FXML
    private TableColumn<Juego, String> colPlataforma;
    @FXML
    private TableColumn<Juego, String> colEstado;

    @FXML
    private Label lblError;

    private final ObservableList<Juego> juegos = FXCollections.observableArrayList();

    private final JuegoDAO dao = new JuegoArchivoDAO();

    // Indica el juego, si es null es un juego nuevo que se esta registrando, si contiene algo, es porque
    // se esta editando un juego existente
    private Juego juegoEnEdicion;

    @FXML
    private void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList(TIPO_ESTRENO, TIPO_CATALOGO, TIPO_CLASICO));
        cmbPlataforma.setItems(FXCollections.observableArrayList(Juego.PLATAFORMAS));
        cmbEstado.setItems(FXCollections.observableArrayList(Juego.ESTADOS));
        cmbClasificacion.setItems(FXCollections.observableArrayList(Juego.CLASIFICACIONES));
        cmbGenero.setItems(FXCollections.observableArrayList(Juego.GENEROS));
        cmbRegion.setItems(FXCollections.observableArrayList(Clasico.REGIONES));

        configurarTabla();
        limpiarFormulario();
        cargarJuegos();
    }

    private void configurarTabla() {
        colCodigo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCodigo()));
        colTitulo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTitulo()));
        colTipo.setCellValueFactory(d -> new SimpleStringProperty(obtenerTipo(d.getValue())));
        colPlataforma.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getPlataforma()));
        colEstado.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEstado()));
        tblJuegos.setItems(juegos);
    }

    // Acciones de botones

    @FXML
    private void registrarJuego() {
        try {
            Juego juego = crearJuegoDesdeFormulario();
            String accion;
            if (juegoEnEdicion == null) {
                dao.insertarJuego(juego);
                accion = " registrado correctamente.";
            } else {
                dao.actualizarJuego(juego);
                accion = " actualizado correctamente.";
            }
            recargarTabla();
            limpiarFormulario();
            mostrarMensaje(juego.getCodigo() + " (" + obtenerTipo(juego) + ")" + accion
                    + " Tarifa diaria: $" + (int) juego.calcularTarifaDiaria());
        } catch (ValidacionException e) {
            mostrarMensaje(e.getMessage());
        }
    }

    // Se cargan los datos del juego seleccionado
    @FXML
    private void editarJuego() {
        Juego seleccionado = tblJuegos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarMensaje("Debe seleccionar un juego de la tabla para editarlo.");
            return;
        }

        juegoEnEdicion = seleccionado;
        cmbTipo.setValue(obtenerTipo(seleccionado));
        cmbTipo.setDisable(true);
        txtCodigo.setText(seleccionado.getCodigo());
        txtTitulo.setText(seleccionado.getTitulo());
        cmbPlataforma.setValue(seleccionado.getPlataforma());
        cmbEstado.setValue(seleccionado.getEstado());
        cmbClasificacion.setValue(seleccionado.getClasificacion());
        cmbGenero.setValue(seleccionado.getGenero());
        txtAnio.setText(String.valueOf(seleccionado.getAnioLanzamiento()));

        if (seleccionado instanceof Estreno) {
            Estreno estreno = (Estreno) seleccionado;
            txtSemanas.setText(String.valueOf(estreno.getSemanasDesdeLanzamiento()));
            chEdicionDeluxe.setSelected(estreno.isDeluxe());
        } else if (seleccionado instanceof Catalogo) {
            Catalogo catalogo = (Catalogo) seleccionado;
            chIncluyeManual.setSelected(catalogo.isIncluyeManual());
            txtMaxJugadores.setText(String.valueOf(catalogo.getMaxJugadores()));
        } else if (seleccionado instanceof Clasico) {
            Clasico clasico = (Clasico) seleccionado;
            txtAnios.setText(String.valueOf(clasico.getAniosAntiguedad()));
            cmbRegion.setValue(clasico.getRegion());
        }

        actualizarCamposPorTipo();
        btnRegistrar.setText(TEXTO_GUARDAR);
        btnCancelar.setDisable(false);
        mostrarMensaje("Editando " + seleccionado.getCodigo() + ".");
    }

    @FXML
    private void cancelarEdicion() {
        limpiarFormulario();
        mostrarMensaje("Edición cancelada.");
    }

    @FXML
    private void eliminarJuego() {
        Juego seleccionado = tblJuegos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarMensaje("Debe seleccionar un juego de la tabla para eliminarlo.");
            return;
        }

        try {
            dao.eliminarJuego(seleccionado.getId());
        } catch (ValidacionException e) {
            mostrarMensaje(e.getMessage());
            return;
        }

        if (!recargarTabla()) {
            return;
        }


        for (Juego juego : juegos) {
            if (juego.getId() == seleccionado.getId()) {
                mostrarMensaje("No se pudo eliminar " + seleccionado.getCodigo()
                        + ". Revise si tiene arriendos asociados.");
                return;
            }
        }

        limpiarFormulario();
        mostrarMensaje(seleccionado.getCodigo() + " eliminado.");
    }


    @FXML
    private void seleccionarTipo() {
        actualizarCamposPorTipo();
    }





    @FXML
    private void abrirVentanaSocios() {
        abrirVentana("VentanaSocios.fxml", "Socios");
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
        } catch (ValidacionException | IOException e) {
            mostrarMensaje("No se pudo abrir la ventana de " + titulo + ".");
        }
    }



    private void cargarJuegos() {
        if (recargarTabla()) {
            if (juegos.isEmpty()) {
                mostrarMensaje("No hay juegos registrados.");
            } else {
                mostrarMensaje(juegos.size() + " juego(s) cargado(s).");
            }
        }
    }

    private boolean recargarTabla() {
        try {
            juegos.setAll(dao.obtenerTodosJuegos());
            return true;
        } catch (ValidacionException e) {
            juegos.clear();
            mostrarMensaje(e.getMessage());
            return false;
        }
    }


    private Juego crearJuegoDesdeFormulario() {
        String tipo = cmbTipo.getValue();
        if (tipo == null) {
            throw new ValidacionException("Debe seleccionar el tipo de juego.");
        }

        int id;
        if (juegoEnEdicion == null) {
            id = 0;                        // juego nuevo
        } else {
            id = juegoEnEdicion.getId();   // se está editando uno existente
        }
        String codigo = txtCodigo.getText().trim().toUpperCase();
        validarCodigo(codigo, id);

        if (txtAnio.getText().trim().isEmpty()) {
            throw new ValidacionException("Debe seleccionar el año de lanzamiento.");
        }
        int anio = Integer.parseInt(txtAnio.getText());

        String titulo = txtTitulo.getText();
        String plataforma = cmbPlataforma.getValue();
        String genero = cmbGenero.getValue();
        String clasificacion = cmbClasificacion.getValue();
        String estado = cmbEstado.getValue();

        if (TIPO_ESTRENO.equals(tipo)) {
            return new Estreno(id, codigo, titulo, plataforma, anio, genero, clasificacion, estado,
                    leerEntero(txtSemanas, "Semanas desde el lanzamiento"), chEdicionDeluxe.isSelected());
        }
        if (TIPO_CATALOGO.equals(tipo)) {
            return new Catalogo(id, codigo, titulo, plataforma, anio, genero, clasificacion, estado,
                    chIncluyeManual.isSelected(), leerEntero(txtMaxJugadores, "Máximo de jugadores"));
        }
        return new Clasico(id, codigo, titulo, plataforma, anio, genero, clasificacion, estado,
                leerEntero(txtAnios, "Años de antigüedad"), cmbRegion.getValue());
    }

    private void validarCodigo(String codigo, int idActual) {
        if (codigo.length() > LARGO_MAXIMO_CODIGO) {
            throw new ValidacionException("El código no puede superar los " + LARGO_MAXIMO_CODIGO + " caracteres.");
        }
        for (Juego juego : juegos) {
            if (juego.getId() != idActual && juego.getCodigo().equalsIgnoreCase(codigo)) {
                throw new ValidacionException("Ya existe un juego con el código " + codigo + ".");
            }
        }
    }

    private int leerEntero(TextField campo, String nombreCampo) {
        try {
            return Integer.parseInt(campo.getText().trim());
        } catch (NumberFormatException e) {
            throw new ValidacionException(nombreCampo + ": debe ingresar un número entero.");
        }
    }

    private String obtenerTipo(Juego juego) {
        if (juego instanceof Estreno) {
            return TIPO_ESTRENO;
        }
        if (juego instanceof Catalogo) {
            return TIPO_CATALOGO;
        }
        return TIPO_CLASICO;
    }

    // Habilita los campos segun el tipo seleccionado
    private void actualizarCamposPorTipo() {
        String tipo = cmbTipo.getValue();
        boolean esEstreno = TIPO_ESTRENO.equals(tipo);
        boolean esCatalogo = TIPO_CATALOGO.equals(tipo);
        boolean esClasico = TIPO_CLASICO.equals(tipo);

        txtSemanas.setDisable(!esEstreno);
        chEdicionDeluxe.setDisable(!esEstreno);
        chIncluyeManual.setDisable(!esCatalogo);
        txtMaxJugadores.setDisable(!esCatalogo);
        txtAnios.setDisable(!esClasico);
        cmbRegion.setDisable(!esClasico);
    }
    
    private void limpiarFormulario() {
        juegoEnEdicion = null;
        cmbTipo.setDisable(false);
        cmbTipo.setValue(null);
        txtCodigo.clear();
        txtTitulo.clear();
        cmbPlataforma.setValue(null);
        cmbEstado.setValue(Juego.ESTADO_DISPONIBLE);
        cmbClasificacion.setValue(null);
        cmbGenero.setValue(null);
        txtAnio.clear();
        txtSemanas.clear();
        chEdicionDeluxe.setSelected(false);
        chIncluyeManual.setSelected(false);
        txtMaxJugadores.clear();
        txtAnios.clear();
        cmbRegion.setValue(null);
        actualizarCamposPorTipo();
        btnRegistrar.setText(TEXTO_REGISTRAR);
        btnCancelar.setDisable(true);
        tblJuegos.getSelectionModel().clearSelection();
    }

    private void mostrarMensaje(String mensaje) {
        lblError.setText(mensaje);
    }
}
