package cl.duoc.serviciostecnicos.controller;

import cl.duoc.serviciostecnicos.dao.SqlServicioTecnicoDAO;
import cl.duoc.serviciostecnicos.model.ServicioTecnico;
import cl.duoc.serviciostecnicos.repository.ServicioTecnicoRepository;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class ServicioController {
    @FXML private TextField txtBuscar, txtCodigo, txtNombre, txtPrecioFijo, txtTarifaHora;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private TableView<ServicioTecnico> tblServicios;
    @FXML private TableColumn<ServicioTecnico, String> colCodigo, colNombre, colTipo, colResultado;
    @FXML private VBox boxDiagnostico, boxReparacion;
    @FXML private HBox boxConfirmacion;
    @FXML private Label lblMensaje;
    @FXML private void onNuevo(){}
    @FXML private void onGuardar(){}
    @FXML private void onCancelar(){}
    @FXML private void onEliminar(){}
    @FXML private void onConfirmar(){}
    @FXML private void onNo(){}

    private final ServicioTecnicoRepository repository =
            new ServicioTecnicoRepository(new SqlServicioTecnicoDAO());
    private final ObservableList<ServicioTecnico> servicios = FXCollections.observableArrayList();

    @FXML
    private void initialize() {
        colCodigo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCodigo()));
        colNombre.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNombre()));
        colTipo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getClass().getSimpleName()));
        colResultado.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().obtenerResultado()));

        tblServicios.setItems(servicios);
        cmbTipo.getItems().addAll("Diagnostico", "Reparacion");
        cargarTabla();

        cmbTipo.valueProperty().addListener((observable, oldValue, newValue) -> mostrarCampos(newValue));
        mostrarCampos(null);
        boxConfirmacion.setVisible(false);
        boxConfirmacion.setManaged(false);
    }

    private void cargarTabla() {
        servicios.setAll(repository.obtenerTodos());
    }

    private void mostrarCampos(String tipo) {
        boolean esDiagnostico = "Diagnostico".equals(tipo);
        boolean esReparacion = "Reparacion".equals(tipo);
        boxDiagnostico.setVisible(esDiagnostico);
        boxDiagnostico.setManaged(esDiagnostico);
        boxReparacion.setVisible(esReparacion);
        boxReparacion.setManaged(esReparacion);
    }
}
