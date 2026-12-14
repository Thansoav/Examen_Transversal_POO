package cl.dulcepastel.dulce_pastel.controller;

import cl.dulcepastel.dulce_pastel.dao.ClienteBDDAO;
import cl.dulcepastel.dulce_pastel.dao.ClienteDAO;
import cl.dulcepastel.dulce_pastel.dao.ProductoBDDAO;
import cl.dulcepastel.dulce_pastel.dao.ProductoDAO;
import cl.dulcepastel.dulce_pastel.model.*;
import cl.dulcepastel.dulce_pastel.util.Navegacion;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.io.IOException;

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

    @FXML private Button btnVolver;



    private Cliente clienteSeleccionado;
    private ClienteDAO clienteDAO = new ClienteBDDAO();
    private ProductoDAO productoDAO = new ProductoBDDAO();



    @FXML
    public void initialize() {
        cmbTipo.getItems().addAll("Torta", "Caja de Cupcakes");
        cmbSaborBizcocho.getItems().addAll("Vainilla", "Chocolate", "Red Velvet", "Naranja");
        cmbCantidadUnidades.getItems().addAll(6, 12, 24);
        cmbTipoCobertura.getItems().addAll("ButterCream", "Queso Crema", "Ganache", "Merengue");

        bloquearFormularioPedido(true);
        habilitarCamposEspecificos(null);

        if (Navegacion.pedidoAEditar != null) {
            Producto pedido = Navegacion.pedidoAEditar;

            //Cliente
            clienteSeleccionado = pedido.getCliente();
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
            txtCodigo.setText(String.valueOf(pedido.getCodigo()));
            txtCodigo.setDisable(true);
            txtDescripcion.setText(pedido.getDescripcion());
            txtDedicatoria.setText(pedido.getDedicatoria());
            chkSinAzucar.setSelected(pedido.isSinAzucar());

            if (pedido instanceof Torta) {
                Torta torta = (Torta) pedido;
                cmbTipo.setValue("Torta");
                habilitarCamposEspecificos("Torta");
                txtCantidadPorciones.setText(String.valueOf(torta.getCantidadPorciones()));
                cmbSaborBizcocho.setValue(torta.getSaborBizcocho());
            } else if (pedido instanceof CajaCupcakes) {
                CajaCupcakes cupcakes = (CajaCupcakes) pedido;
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
            return;
        }
       try {

           Cliente encontrado = clienteDAO.buscarPorRut(rut);

           if (encontrado != null) {
               clienteSeleccionado = encontrado;
               txtNombre.setText(encontrado.getNombreCompleto());
               txtTelefono.setText(encontrado.getTelefono());
               txtRut.setDisable(true);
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

        } catch (NegocioException ex) {
           mostrarAlerta(Alert.AlertType.ERROR, "ERROR", ex.getMessage());
       }


    }

    public void onRegistrarButtonClick(ActionEvent actionEvent){
        try {
            String rut = txtRut.getText().trim();
            String nombre = txtNombre.getText().trim();
            String telefono = txtTelefono.getText().trim();

            Cliente nuevo = new Cliente(rut, nombre, telefono);
            clienteDAO.insertar(nuevo);
            clienteSeleccionado = nuevo;

            txtRut.setDisable(true);
            txtNombre.setDisable(true);
            txtTelefono.setDisable(true);
            btnRegistrar.setDisable(true);
            bloquearFormularioPedido(false);
            mostrarAlerta(Alert.AlertType.CONFIRMATION,"Registro exitoso","Cliente registrado correctamente. Ahora complete el pedido.");
        } catch (NegocioException ex) {
            mostrarAlerta(Alert.AlertType.ERROR, "ERROR", ex.getMessage());
        }
    }


    public void onLimpiarButtonClick(ActionEvent actionEvent) {clienteSeleccionado = null;
        txtRut.clear();
        txtNombre.clear();
        txtTelefono.clear();
        txtRut.setDisable(false);
        txtNombre.setDisable(false);
        txtTelefono.setDisable(false);
        btnRegistrar.setDisable(false);
        bloquearFormularioPedido(true);
    }

    public void onGuardarButtonClick(ActionEvent actionEvent) throws IOException {
        try {
            if (clienteSeleccionado == null) {
                mostrarAlerta(Alert.AlertType.ERROR, "ERROR", "Debe seleccionar o registrar un cliente primero.");
                return;
            }

            String tipo = cmbTipo.getValue();
            if (tipo == null) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error", "Seleccione el tipo de producto (Torta o Caja de Cupcakes).");
                return;
            }

            int codigo;
            try {
                codigo = Integer.parseInt(txtCodigo.getText().trim());
            } catch (NumberFormatException ex) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error", "El código debe ser un número entero (ej: 1024).");
                return;
            }

            if (Navegacion.pedidoAEditar == null) {
                for (Producto p : Navegacion.listaPedidos) {
                    if (p.getCodigo() == codigo) {
                        mostrarAlerta(Alert.AlertType.ERROR, "Error","Ya existe un pedido con el código " + codigo + ".");
                        return;
                    }
                }
            }

            String descripcion = txtDescripcion.getText().trim();
            String dedicatoria = txtDedicatoria.getText().trim();
            boolean sinAzucar = chkSinAzucar.isSelected();




            Producto productoResultado;
            if ("Torta".equals(tipo)) {
                int porciones;
                try {
                    porciones = Integer.parseInt(txtCantidadPorciones.getText().trim());
                } catch (NumberFormatException ex) {
                    mostrarAlerta(Alert.AlertType.ERROR, "Error", "La cantidad de porciones debe ser un número entero entre 10 y 50.");
                    return;
                }
                String sabor = cmbSaborBizcocho.getValue();
                productoResultado = new Torta(codigo, descripcion, dedicatoria, sinAzucar, clienteSeleccionado, porciones, sabor);
            } else {
                Integer unidades = cmbCantidadUnidades.getValue();
                if (unidades == null) {
                    mostrarAlerta(Alert.AlertType.ERROR, "Error","Seleccione la cantidad de unidades (6, 12 o 24).");
                    return;
                }
                String cobertura = cmbTipoCobertura.getValue();
                productoResultado = new CajaCupcakes(codigo, descripcion, dedicatoria, sinAzucar, clienteSeleccionado, unidades, cobertura);
            }

            if (Navegacion.pedidoAEditar == null) {
                productoDAO.insertar(productoResultado);
            } else {
                productoResultado.setEstado(Navegacion.pedidoAEditar.getEstado());
                productoDAO.actualizar(productoResultado);
                }
            Navegacion.pedidoAEditar = null;
            Navegacion.cambiarVista(actionEvent, "main-view.fxml", "Dulce Pastel - Gestión de Pedidos");


            } catch (NegocioException ex) {
            mostrarAlerta(Alert.AlertType.ERROR, "ERROR", ex.getMessage());
        }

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

    public void onVolverButtonClick(ActionEvent actionEvent) throws IOException {
        Navegacion.pedidoAEditar = null;
        Navegacion.cambiarVista(actionEvent, "main-view.fxml", "Gestion Dulce Pastel");
    }

    public void onCambiarTipo(ActionEvent actionEvent) {
        habilitarCamposEspecificos(cmbTipo.getValue());
    }
}
