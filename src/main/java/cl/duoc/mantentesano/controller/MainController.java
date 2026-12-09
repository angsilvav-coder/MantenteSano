package cl.duoc.mantentesano.controller;

import cl.duoc.mantentesano.App;
import cl.duoc.mantentesano.dao.EvaluacionDAO;
import cl.duoc.mantentesano.dao.EvaluacionDAOImpl;
import cl.duoc.mantentesano.dao.PersistenciaException;
import cl.duoc.mantentesano.model.EvaluacionCorporal;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MainController {
    private final EvaluacionDAO dao = new EvaluacionDAOImpl();
    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");
    private List<EvaluacionCorporal> lista = new ArrayList<>();

    @FXML private TextField TXTBuscar;
    @FXML private Button BTNNuevo;
    @FXML private TableView<EvaluacionCorporal> TVEvaluaciones;
    @FXML private TableColumn<EvaluacionCorporal, String> COLCodigo;
    @FXML private TableColumn<EvaluacionCorporal, String> COLTipo;
    @FXML private TableColumn<EvaluacionCorporal, String> COLCliente;
    @FXML private TableColumn<EvaluacionCorporal, String> COLEstado;
    @FXML private TableColumn<EvaluacionCorporal, String> COLCosto;
    @FXML private TableColumn<EvaluacionCorporal, String> COLIMC;
    @FXML private Button BTNActualizar;
    @FXML private Button BTNEditar;
    @FXML private Button BTNEliminar;

    @FXML
    private void initialize() {
        COLCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        COLTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        COLCliente.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCliente().toString()));
        COLEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));
        COLCosto.setCellValueFactory(c ->
                new SimpleStringProperty(formatearCosto(c.getValue().calcularCosto())));
        COLIMC.setCellValueFactory(c ->
                new SimpleStringProperty(String.format(LOCALE_CL, "%.2f", c.getValue().calcularIMC())));
        TVEvaluaciones.setPlaceholder(new Label("Sin evaluaciones registradas"));
        TXTBuscar.textProperty().addListener((obs, anterior, actual) -> filtrarEvaluaciones());
        cargarEvaluaciones();
    }

    @FXML
    private void cargarEvaluaciones() {
        try {
            lista = dao.obtenerTodos();
            filtrarEvaluaciones();
        } catch (PersistenciaException e) {
            lista.clear();
            TVEvaluaciones.getItems().clear();
            mostrarError(e.getMessage());
        }
    }

    private void filtrarEvaluaciones() {
        String texto = TXTBuscar.getText().trim().toUpperCase(LOCALE_CL);
        String rutBuscado = texto.replace(".", "").replace("-", "");
        List<EvaluacionCorporal> filtradas = new ArrayList<>();
        for (EvaluacionCorporal evaluacion : lista) {
            String rut = evaluacion.getCliente().getRut();
            String rutSinFormato = rut.replace(".", "").replace("-", "");
            if (evaluacion.getCodigo().contains(texto) || rut.contains(texto)
                    || (!rutBuscado.isEmpty() && rutSinFormato.contains(rutBuscado))) {
                filtradas.add(evaluacion);
            }
        }
        TVEvaluaciones.setItems(FXCollections.observableArrayList(filtradas));
    }

    @FXML
    private void abrirNuevo() {
        abrirFormulario(null);
    }

    @FXML
    private void editarSeleccion() {
        EvaluacionCorporal seleccionada = TVEvaluaciones.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Selecciona una evaluación de la tabla para editar.");
            return;
        }
        abrirFormulario(seleccionada);
    }

    private void abrirFormulario(EvaluacionCorporal evaluacion) {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("view/formulario-view.fxml"));
            Scene scene = new Scene(loader.load());
            FormularioController controller = loader.getController();
            if (evaluacion != null) {
                controller.cargarEvaluacion(evaluacion);
            }
            Stage stage = new Stage();
            stage.setTitle(evaluacion == null ? "Nueva evaluación" : "Editar evaluación");
            stage.initOwner(TVEvaluaciones.getScene().getWindow());
            stage.initModality(Modality.WINDOW_MODAL);
            stage.setScene(scene);
            stage.showAndWait();
            cargarEvaluaciones();
        } catch (IOException e) {
            mostrarError("No fue posible abrir el formulario de evaluación.");
        }
    }

    @FXML
    private void eliminarSeleccion() {
        EvaluacionCorporal seleccionada = TVEvaluaciones.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Selecciona una evaluación de la tabla para eliminar.");
            return;
        }
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.initOwner(TVEvaluaciones.getScene().getWindow());
        confirmacion.setTitle("Eliminar evaluación");
        confirmacion.setHeaderText(null);
        confirmacion.setContentText("¿Deseas eliminar la evaluación " + seleccionada.getCodigo() + "?");
        if (confirmacion.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }
        try {
            dao.eliminar(seleccionada.getCodigo());
            cargarEvaluaciones();
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    private String formatearCosto(double costo) {
        return String.format(LOCALE_CL, "$%,.0f", costo);
    }

    private void mostrarError(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        if (TVEvaluaciones.getScene() != null) {
            alerta.initOwner(TVEvaluaciones.getScene().getWindow());
        }
        alerta.setTitle("MantenteSano");
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}
