package cl.duoc.serviciostecnicos.controller;

import cl.duoc.serviciostecnicos.dao.SqlServicioTecnicoDAO;
import cl.duoc.serviciostecnicos.exception.PersistenciaException;
import cl.duoc.serviciostecnicos.exception.ValidacionException;
import cl.duoc.serviciostecnicos.model.Diagnostico;
import cl.duoc.serviciostecnicos.model.Reparacion;
import cl.duoc.serviciostecnicos.model.ServicioTecnico;
import cl.duoc.serviciostecnicos.repository.ServicioTecnicoRepository;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.math.BigDecimal;

public class ServicioController {
    @FXML private TextField txtBuscar, txtCodigo, txtNombre, txtPrecioFijo, txtTarifaHora;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private TableView<ServicioTecnico> tblServicios;
    @FXML private TableColumn<ServicioTecnico, String> colCodigo, colNombre, colTipo, colResultado;
    @FXML private VBox boxDiagnostico, boxReparacion;
    @FXML private HBox boxConfirmacion;
    @FXML private Label lblMensaje;
    @FXML private void onNuevo(){ limpiar();}
    @FXML private void onCancelar(){limpiar();}
    @FXML private void onEliminar(){}
    @FXML private void onConfirmar(){}
    @FXML private void onNo(){}
    @FXML private void onGuardar(){
        ServicioTecnico seleccionado = tblServicios.getSelectionModel().getSelectedItem();
        String tipo = cmbTipo.getValue();

        if(tipo==null){
            lblMensaje.setText("Seleccione un tipo de servicio");
            return;
        }

        try {
            String codigo = txtCodigo.getText().trim();
            String nombre = txtNombre.getText().trim();
            ServicioTecnico servicio;
            if(tipo.equals("Diagnostico")){
                BigDecimal precioFijo = new BigDecimal(txtPrecioFijo.getText().trim());
                servicio = new Diagnostico(codigo, nombre, precioFijo);
            } else {
                BigDecimal tarifaHora = new BigDecimal(txtTarifaHora.getText().trim());
                servicio = new Reparacion(codigo, nombre, tarifaHora);
            }

            if(seleccionado==null){
                repository.insertar(servicio);
            } else {
                servicio.setId(seleccionado.getId());
                repository.actualizar(servicio);
            }
            cargarTabla();
            limpiar();
            lblMensaje.setText("Servicio guardado");
        } catch (NumberFormatException e) {
            lblMensaje.setText("El valor debe ser un número sin puntos.");
        } catch (ValidacionException | PersistenciaException e) {
            lblMensaje.setText(e.getMessage());
        }
    }

    private final ServicioTecnicoRepository repository =
            new ServicioTecnicoRepository(new SqlServicioTecnicoDAO());
    private final ObservableList<ServicioTecnico> servicio = FXCollections.observableArrayList();

    @FXML
    private void initialize() {
        colCodigo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCodigo()));
        colNombre.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNombre()));
        colTipo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getClass().getSimpleName()));
        colResultado.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().obtenerResultado()));

        tblServicios.setItems(servicio);
        cmbTipo.getItems().addAll("Diagnostico", "Reparacion");
        cargarTabla();

        cmbTipo.valueProperty().addListener((observable, oldValue, newValue)
                -> mostrarCampos(newValue));
            mostrarCampos(null);
            boxConfirmacion.setVisible(false);
            boxConfirmacion.setManaged(false);

        tblServicios.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue)
                -> cargarFormulario(newValue));
    }

    private void cargarTabla() {
        servicio.setAll(repository.obtenerTodos());
    }

    private void mostrarCampos(String tipo) {
        boolean esDiagnostico = "Diagnostico".equals(tipo);
        boolean esReparacion = "Reparacion".equals(tipo);
        boxDiagnostico.setVisible(esDiagnostico);
        boxDiagnostico.setManaged(esDiagnostico);
        boxReparacion.setVisible(esReparacion);
        boxReparacion.setManaged(esReparacion);
    }

    private void cargarFormulario(ServicioTecnico servicio) {
        if(servicio == null) {
            return;
        }
        txtCodigo.setText(servicio.getCodigo());
        txtNombre.setText(servicio.getNombre());
        cmbTipo.setValue(servicio.getClass().getSimpleName());

        if(servicio instanceof Diagnostico diagnostico){
            txtPrecioFijo.setText(diagnostico.getPrecioFijo().toPlainString());
        } else if(servicio instanceof Reparacion reparacion){
            txtTarifaHora.setText(reparacion.getTarifaHora().toPlainString());
        }
    }

    private void limpiar() {
        txtCodigo.clear();
        txtNombre.clear();
        txtPrecioFijo.clear();
        txtTarifaHora.clear();
        cmbTipo.setValue(null);
        lblMensaje.setText("");
    }
}