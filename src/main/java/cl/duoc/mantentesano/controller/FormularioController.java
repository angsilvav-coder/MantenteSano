package cl.duoc.mantentesano.controller;

import cl.duoc.mantentesano.dao.ClienteDAO;
import cl.duoc.mantentesano.dao.ClienteDAOImpl;
import cl.duoc.mantentesano.dao.EvaluacionDAO;
import cl.duoc.mantentesano.dao.EvaluacionDAOImpl;
import cl.duoc.mantentesano.dao.PersistenciaException;
import cl.duoc.mantentesano.model.Cliente;
import cl.duoc.mantentesano.model.EvaluacionCorporal;
import cl.duoc.mantentesano.model.EvaluacionInicial;
import cl.duoc.mantentesano.model.EvaluacionSeguimiento;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class FormularioController {
    private final ClienteDAO clienteDAO = new ClienteDAOImpl();
    private final EvaluacionDAO dao = new EvaluacionDAOImpl();

    @FXML private TextField txtCodigo;
    @FXML private ComboBox<String> cbTipo;
    @FXML private ComboBox<String> cbEstado;
    @FXML private ComboBox<Cliente> cbCliente;
    @FXML private CheckBox chkNuevoCliente;
    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private TextField txtApellido;
    @FXML private TextField txtEdad;
    @FXML private TextField txtPesoActual;
    @FXML private TextField txtEstatura;
    @FXML private TextField txtDuracionConsulta;
    @FXML private CheckBox chkIncluyeInforme;
    @FXML private TextField txtPesoAnterior;
    @FXML private TextField txtCantidadControles;
    @FXML private Label lblIMC;
    @FXML private Label lblClasificacion;
    @FXML private Label lblCosto;
    @FXML private Label lblMensaje;
    @FXML private Button btnGuardar;
    @FXML private Button btnCancelar;

    private EvaluacionCorporal enEdicion;

    @FXML
    private void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList("Inicial", "Seguimiento"));
        cbEstado.setItems(FXCollections.observableArrayList("Pendiente", "En evaluación", "Finalizada"));
        cbEstado.setValue("Pendiente");
        cbEstado.setDisable(true);
        onCambiarTipo();
        onNuevoCliente();

        txtCodigo.textProperty().addListener((obs, anterior, actual) -> actualizarResultados());
        txtRut.textProperty().addListener((obs, anterior, actual) -> actualizarResultados());
        txtNombre.textProperty().addListener((obs, anterior, actual) -> actualizarResultados());
        txtApellido.textProperty().addListener((obs, anterior, actual) -> actualizarResultados());
        txtEdad.textProperty().addListener((obs, anterior, actual) -> actualizarResultados());
        txtPesoActual.textProperty().addListener((obs, anterior, actual) -> actualizarResultados());
        txtEstatura.textProperty().addListener((obs, anterior, actual) -> actualizarResultados());
        txtDuracionConsulta.textProperty().addListener((obs, anterior, actual) -> actualizarResultados());
        txtPesoAnterior.textProperty().addListener((obs, anterior, actual) -> actualizarResultados());
        txtCantidadControles.textProperty().addListener((obs, anterior, actual) -> actualizarResultados());
        chkIncluyeInforme.selectedProperty().addListener((obs, anterior, actual) -> actualizarResultados());
        cbCliente.valueProperty().addListener((obs, anterior, actual) -> actualizarResultados());
        cbEstado.valueProperty().addListener((obs, anterior, actual) -> actualizarResultados());
        try {
            cbCliente.setItems(FXCollections.observableArrayList(clienteDAO.obtenerTodos()));
        } catch (PersistenciaException e) {
            lblMensaje.setText(e.getMessage());
        }
    }

    @FXML
    private void onCambiarTipo() {
        boolean inicial = "Inicial".equals(cbTipo.getValue());
        boolean seguimiento = "Seguimiento".equals(cbTipo.getValue());
        txtDuracionConsulta.setDisable(!inicial);
        chkIncluyeInforme.setDisable(!inicial);
        txtPesoAnterior.setDisable(!seguimiento);
        txtCantidadControles.setDisable(!seguimiento);
        actualizarResultados();
    }

    @FXML
    private void onNuevoCliente() {
        boolean nuevo = chkNuevoCliente.isSelected();
        cbCliente.setDisable(nuevo);
        txtRut.setDisable(!nuevo);
        txtNombre.setDisable(!nuevo);
        txtApellido.setDisable(!nuevo);
        txtEdad.setDisable(!nuevo);
        actualizarResultados();
    }

    public void cargarEvaluacion(EvaluacionCorporal evaluacion) {
        if (evaluacion == null) {
            return;
        }
        enEdicion = evaluacion;
        txtCodigo.setText(evaluacion.getCodigo());
        txtCodigo.setEditable(false);
        cbTipo.setValue(evaluacion.getTipo());
        cbEstado.setValue(evaluacion.getEstado());
        cbEstado.setDisable(false);
        chkNuevoCliente.setSelected(false);
        onNuevoCliente();
        seleccionarCliente(evaluacion.getCliente());
        txtPesoActual.setText(String.valueOf(evaluacion.getPesoActual()));
        txtEstatura.setText(String.valueOf(evaluacion.getEstatura()));
        txtDuracionConsulta.clear();
        chkIncluyeInforme.setSelected(false);
        txtPesoAnterior.clear();
        txtCantidadControles.clear();
        if (evaluacion instanceof EvaluacionInicial inicial) {
            txtDuracionConsulta.setText(String.valueOf(inicial.getDuracionConsulta()));
            chkIncluyeInforme.setSelected(inicial.isIncluyeInforme());
        } else if (evaluacion instanceof EvaluacionSeguimiento seguimiento) {
            txtPesoAnterior.setText(String.valueOf(seguimiento.getPesoAnterior()));
            txtCantidadControles.setText(String.valueOf(seguimiento.getCantidadControles()));
        }
        btnGuardar.setText("Guardar cambios");
        onCambiarTipo();
    }

    @FXML
    private void onGuardar() {
        try {
            EvaluacionCorporal evaluacion = crearDesdeFormulario();
            if (enEdicion == null) {
                for (EvaluacionCorporal e : dao.obtenerTodos()) {
                    if (e.getCodigo().equals(evaluacion.getCodigo())) {
                        throw new IllegalArgumentException("El código de evaluación ya está registrado.");
                    }
                }
            }
            if (chkNuevoCliente.isSelected()) {
                Cliente cliente = evaluacion.getCliente();
                if (clienteDAO.obtenerPorRut(cliente.getRut()) != null) {
                    cbCliente.setItems(FXCollections.observableArrayList(clienteDAO.obtenerTodos()));
                    throw new IllegalArgumentException("El RUT ya está registrado. Seleccione el cliente existente.");
                }
                clienteDAO.insertar(cliente);
                seleccionarCliente(cliente);
                chkNuevoCliente.setSelected(false);
                onNuevoCliente();
            }
            if (enEdicion == null) {
                dao.insertar(evaluacion);
            } else {
                dao.actualizar(evaluacion);
            }
            cerrarVentana();
        } catch (IllegalArgumentException | PersistenciaException e) {
            lblMensaje.setText(e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        cerrarVentana();
    }

    private EvaluacionCorporal crearDesdeFormulario() {
        String tipo = cbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Seleccione un tipo de evaluación.");
        }
        Cliente cliente;
        if (chkNuevoCliente.isSelected()) {
            cliente = new Cliente(txtRut.getText().trim(), txtNombre.getText(),
                    txtApellido.getText(), leerEntero(txtEdad, "la edad"));
        } else {
            cliente = cbCliente.getValue();
            if (cliente == null) {
                throw new IllegalArgumentException("Seleccione un cliente o registre uno nuevo.");
            }
        }
        String codigo = enEdicion == null ? txtCodigo.getText().trim() : enEdicion.getCodigo();
        double peso = leerDecimal(txtPesoActual, "el peso actual");
        double estatura = leerDecimal(txtEstatura, "la estatura");
        EvaluacionCorporal evaluacion;
        if ("Inicial".equals(tipo)) {
            evaluacion = new EvaluacionInicial(codigo, cliente, peso, estatura,
                    leerEntero(txtDuracionConsulta, "la duración de la consulta"), chkIncluyeInforme.isSelected());
        } else if ("Seguimiento".equals(tipo)) {
            evaluacion = new EvaluacionSeguimiento(codigo, cliente, peso, estatura,
                    leerDecimal(txtPesoAnterior, "el peso anterior"),
                    leerEntero(txtCantidadControles, "la cantidad de controles"));
        } else {
            throw new IllegalArgumentException("Seleccione un tipo de evaluación válido.");
        }
        if (enEdicion != null) {
            evaluacion.setEstado(cbEstado.getValue());
        }
        return evaluacion;
    }

    private int leerEntero(TextField campo, String nombre) {
        try {
            return Integer.parseInt(campo.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Ingrese un número entero válido para " + nombre + ".");
        }
    }

    private double leerDecimal(TextField campo, String nombre) {
        try {
            return Double.parseDouble(campo.getText().trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Ingrese un número válido para " + nombre + ".");
        }
    }

    private void actualizarResultados() {
        try {
            EvaluacionCorporal evaluacion = crearDesdeFormulario();
            lblIMC.setText(String.format("%.2f", evaluacion.calcularIMC()));
            lblClasificacion.setText(evaluacion.clasificarIMC());
            lblCosto.setText(String.format("$%.0f", evaluacion.calcularCosto()));
        } catch (IllegalArgumentException e) {
            lblIMC.setText("—");
            lblClasificacion.setText("—");
            lblCosto.setText("$0");
        }
    }

    private void seleccionarCliente(Cliente cliente) {
        for (Cliente c : cbCliente.getItems()) {
            if (c.getRut().equals(cliente.getRut())) {
                cbCliente.setValue(c);
                return;
            }
        }
        cbCliente.getItems().add(cliente);
        cbCliente.setValue(cliente);
    }

    private void cerrarVentana() {
        Stage stage = (Stage) btnCancelar.getScene().getWindow();
        stage.close();
    }
}
