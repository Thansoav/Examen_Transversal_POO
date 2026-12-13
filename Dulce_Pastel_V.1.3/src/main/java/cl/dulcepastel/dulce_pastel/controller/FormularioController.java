package cl.dulcepastel.dulce_pastel.controller;

import cl.dulcepastel.dulce_pastel.model.CajaCupcakes;
import cl.dulcepastel.dulce_pastel.model.Cliente;
import cl.dulcepastel.dulce_pastel.model.Producto;
import cl.dulcepastel.dulce_pastel.model.Torta;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class FormularioController {

    //FXML
    //Cliente
    @FXML private TextField txtRut;
    @FXML private TextField txtNombre ;
    @FXML private TextField txtTelefono;
    @FXML private Button btnBuscar;
    @FXML private Button btnLimpiar;
    @FXML private Button btnRegistrar;
    //Producto
    @FXML private ComboBox<String> cmbTipo;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtDescripcion;
    @FXML private TextField txtDedicatoria;
    @FXML private CheckBox chkSinAzucar;
    @FXML private Button btnGuardarPedido;

    //Torta
    @FXML private TextField txtCantidadPorciones;
    @FXML private ComboBox<String> cmbSaborBizcocho;
    //CajaCupcakes
    @FXML private ComboBox<Integer> cmbCantidadUnidades;
    @FXML private ComboBox<String> cmbTipoCobertura;

    private ObservableList<Cliente> clientesExistentes;
    private ObservableList<Producto> pedidosExistentes;
    private Producto pedidoEnEdicion;
    private Cliente clienteSeleccionado;

    private boolean guardadoExitoso = false;
    private Producto productoResultado;

    @FXML
    public void initialize() {
        cmbTipo.getItems().addAll("Torta", "Caja de Cupcakes");
        cmbSaborBizcocho.getItems().addAll("Vainilla", "Chocolate", "Red Velvet", "Zanahoria", "Naranja");
        cmbCantidadUnidades.getItems().addAll(6, 12, 24);
        cmbTipoCobertura.getItems().addAll("Buttercream", "Frosting de queso", "Ganache de chocolate", "Merengue suizo");

        bloquearFormularioPedido(true);
        habilitarCamposEspecificos(null);
    }

    public void inicializarDatos(ObservableList<Cliente> clientes, ObservableList<Producto> pedidos, Producto pedidoAEditar) {
        this.clientesExistentes = clientes;
        this.pedidosExistentes = pedidos;
        this.pedidoEnEdicion = pedidoAEditar;

        if (pedidoAEditar != null) {
            // datos cliente
            clienteSeleccionado = pedidoAEditar.getCliente();
            txtRut.setText(clienteSeleccionado.getRut());
            txtNombre.setText(clienteSeleccionado.getNombreCompleto());
            txtTelefono.setText(clienteSeleccionado.getTelefono());

            txtRut.setDisable(true);
            btnBuscar.setDisable(true);
            txtNombre.setDisable(true);
            txtTelefono.setDisable(true);
            btnRegistrar.setDisable(true);
            btnLimpiar.setDisable(true);

            bloquearFormularioPedido(false);
            txtCodigo.setText(String.valueOf(pedidoAEditar.getCodigo()));
            txtCodigo.setDisable(true);
            txtDescripcion.setText(pedidoAEditar.getDescripcion());
            txtDedicatoria.setText(pedidoAEditar.getDedicatoria());
            chkSinAzucar.setSelected(pedidoAEditar.isSinAzucar());

            if (pedidoAEditar instanceof Torta) {
                Torta torta = (Torta) pedidoAEditar;
                cmbTipo.setValue("Torta");
                habilitarCamposEspecificos("Torta");
                txtCantidadPorciones.setText(String.valueOf(torta.getCantidadPorciones()));
                cmbSaborBizcocho.setValue(torta.getSaborBizcocho());
            } else if (pedidoAEditar instanceof CajaCupcakes) {
                CajaCupcakes cupcakes = (CajaCupcakes) pedidoAEditar;
                cmbTipo.setValue("Caja de Cupcakes");
                habilitarCamposEspecificos("Caja de Cupcakes");
                cmbCantidadUnidades.setValue(cupcakes.getCantidadUnidades());
                cmbTipoCobertura.setValue(cupcakes.getTipoCobertura());
            }
            cmbTipo.setDisable(true);

        }
    }



    public void onBuscarButtonClick(ActionEvent actionEvent) {
        String rut =  txtRut.getText().trim();
        if (rut.isEmpty()){
            mostrarAlerta(Alert.AlertType.ERROR, "ERROR", "Ingrese un Rut para buscar");
        }
        Cliente encontrado = null;
        for (Cliente c : clientesExistentes) {
            if (c.getRut().equalsIgnoreCase(rut)) {
                encontrado = c;
                break;
            }
        }
        if (encontrado != null) {
            clienteSeleccionado = encontrado;
            txtNombre.setText(encontrado.getNombreCompleto());
            txtTelefono.setText(encontrado.getTelefono());
            txtNombre.setDisable(true);
            txtTelefono.setDisable(true);
            btnRegistrar.setDisable(true);
            bloquearFormularioPedido(false);
        } else {
            clienteSeleccionado = null;
            txtNombre.clear();
            txtTelefono.clear();
            txtNombre.setDisable(false);
            txtTelefono.setDisable(false);
            btnRegistrar.setDisable(false);
            bloquearFormularioPedido(true);
            mostrarAlerta(Alert.AlertType.INFORMATION, "Información", "Cliente no encontrado, complete nuevamente los campos");
        }
    }

    public void onRegistrarButtonClick(ActionEvent actionEvent) {
    }

    public void onLimpiarButtonClick(ActionEvent actionEvent) {
    }

    public void onGuardarButtonClick(ActionEvent actionEvent) {
        
    }

    private void habilitarCamposEspecificos(String tipo) {
        boolean esTorta = "Torta".equals(tipo);
        boolean esCupcakes = "Caja de Cupcakes".equals(tipo);

        txtCantidadPorciones.setDisable(!esTorta);
        cmbSaborBizcocho.setDisable(!esTorta);

        cmbCantidadUnidades.setDisable(!esCupcakes);
        cmbTipoCobertura.setDisable(!esCupcakes);
    }

    private void bloquearFormularioPedido(boolean bloquear) {
        cmbTipo.setDisable(bloquear);
        txtCodigo.setDisable(bloquear);
        txtDescripcion.setDisable(bloquear);
        txtDedicatoria.setDisable(bloquear);
        chkSinAzucar.setDisable(bloquear);
        btnGuardarPedido.setDisable(bloquear);

        if (bloquear) {
            habilitarCamposEspecificos(null);
        } else {
            habilitarCamposEspecificos(cmbTipo.getValue());
        }
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}
