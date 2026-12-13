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
    @FXML private ComboBox<String> cmbFiltro;
    @FXML private void onNuevo(){limpiar();}
    @FXML private void onCancelar(){limpiar();}
    @FXML private void onConfirmar(){
        ServicioTecnico seleccionado = tblServicios.getSelectionModel().getSelectedItem();
        if(seleccionado == null){
            return;
        }
        try {repository.eliminar(seleccionado.getId());
            cargarTabla();
            limpiar();
            lblMensaje.setText("Servicio eliminado");
        } catch (PersistenciaException ex) {
            lblMensaje.setText(ex.getMessage());
        }
    }
    @FXML private void onEliminar(){
        if(tblServicios.getSelectionModel().getSelectedItem() == null){
            lblMensaje.setText("Debe seleccionar un servicio.");
            return;
        }
        mostrarConfirmacion(true);
    }
    @FXML private void onNo(){
        mostrarConfirmacion(false);
        lblMensaje.setText("Se canceló la operación-{ñ.");
    }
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

        cmbFiltro.getItems().addAll("Todos","Diagnostico", "Reparacion");
        cmbFiltro.setValue("Todos");
        cmbFiltro.valueProperty().addListener((observable, oldValue, newValue)
                -> {cargarTabla();});
        tblServicios.setItems(servicio);
        cmbTipo.getItems().addAll("Diagnostico", "Reparacion");
        txtBuscar.textProperty().addListener((observable, oldValue, newValue)
                -> cargarTabla());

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
        String texto = txtBuscar.getText().trim();
        String filtro = cmbFiltro.getValue();
        if (!filtro.equals("Todos")) {
            servicio.setAll(repository.buscar(texto, filtro));
        } else if (texto.isBlank()) {
            servicio.setAll(repository.obtenerTodos());
        } else {
            servicio.setAll(repository.buscar(texto));
        }

        for (ServicioTecnico s : servicio) {
            System.out.println(s.getCodigo()+"->"+s.obtenerResultado());
        }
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
        mostrarConfirmacion(false);
    }

    private void limpiar() {
        txtCodigo.clear();
        txtNombre.clear();
        txtPrecioFijo.clear();
        txtTarifaHora.clear();
        cmbTipo.setValue(null);
        lblMensaje.setText("");
        tblServicios.getSelectionModel().clearSelection();
        mostrarConfirmacion(false);
    }

    private void mostrarConfirmacion(boolean mostrar){
        boxConfirmacion.setVisible(mostrar);
        boxConfirmacion.setManaged(mostrar);
    }
}