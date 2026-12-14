package cl.dulcepastel.dulce_pastel.controller;

import cl.dulcepastel.dulce_pastel.dao.ProductoBDDAO;
import cl.dulcepastel.dulce_pastel.dao.ProductoDAO;
import cl.dulcepastel.dulce_pastel.model.*;
import cl.dulcepastel.dulce_pastel.util.Navegacion;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;


import javafx.scene.control.TextField;


import java.io.IOException;
import java.util.Optional;

public class MainController {

    //FXML
    @FXML private TextField txtBuscar;
    @FXML private TableView<Producto> tblPedidos;
    @FXML private TableColumn<Producto, String> colCodigo;
    @FXML private TableColumn<Producto, String> colTipo;
    @FXML private TableColumn<Producto, String> colCliente;
    @FXML private TableColumn<Producto, String> colEstado;
    @FXML private TableColumn<Producto, String> colTotal;

    private ProductoDAO productoDAO = new ProductoBDDAO();

    @FXML
    public void initialize() {

        colCodigo.setCellValueFactory(new PropertyValueFactory<>("codigo"));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));


        colTipo.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue() instanceof Torta ? "Torta" : "Caja de Cupcakes"));

        colCliente.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getCliente().getNombreCompleto() + " (" + d.getValue().getCliente().getRut() + ")"));

        colTotal.setCellValueFactory(d -> new SimpleStringProperty(
                "$" + d.getValue().calcularPrecioTotal()));

        try {
            Navegacion.listaPedidos.setAll(productoDAO.obtenerTodos());
        } catch (NegocioException ex){
            mostrarAlerta(Alert.AlertType.ERROR, "ERROR", "Error en la base de datos");
        }

        tblPedidos.setItems(Navegacion.listaPedidos);
    }


    public void onEditarButtonClick(ActionEvent actionEvent) throws IOException {
        Producto seleccionado = tblPedidos.getSelectionModel().getSelectedItem();

        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Aviso", "Seleccione un pedido de la tabla para editar.");
            return;
        }
        if (seleccionado.getEstado() == EstadoPedido.ENTREGADO) {
            mostrarAlerta(Alert.AlertType.WARNING, "Acción no permitida", "No se puede editar un pedido entregado.");
            return;
        }

        Navegacion.pedidoAEditar = seleccionado;

        Navegacion.cambiarVista(actionEvent, "FomularioPedido.fxml", "Editar Pedido");
    }

    public void onButtonNuevoClick(ActionEvent actionEvent) throws  IOException {
        Navegacion.pedidoAEditar = null;
        Navegacion.cambiarVista(actionEvent, "FomularioPedido.fxml", "Nuevo Pedido");
    }

    public void onEliminarButtonClick(ActionEvent actionEvent) {
        Producto seleccionado = tblPedidos.getSelectionModel().getSelectedItem();

        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Aviso", "Seleccione un pedido de la tabla para eliminar.");
            return;
        }
        if (seleccionado.getEstado() == EstadoPedido.ENTREGADO) {
            mostrarAlerta(Alert.AlertType.WARNING, "Acción no permitida", "No se puede eliminar un pedido entregado.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("¿Eliminar el pedido N° " + seleccionado.getCodigo() + "?");
        confirmacion.setContentText("Esta acción no se puede deshacer.");

        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isPresent() && respuesta.get() == ButtonType.OK) {
            try {
                productoDAO.eliminar(seleccionado.getCodigo());
                Navegacion.listaPedidos.remove(seleccionado);
                onBuscarButtonClick(actionEvent);

            } catch (NegocioException ex) {
                mostrarAlerta(Alert.AlertType.ERROR, "ERROR", "Error al eliminar el pedido."+ ex.getMessage());
            }

        }
    }



    public void onAvanzarButtonClick(ActionEvent actionEvent) {
        Producto seleccionado = tblPedidos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Aviso", "Seleccione un pedido para avanzar su estado.");
            return;
        }
        EstadoPedido actual = seleccionado.getEstado();
        if (actual == EstadoPedido.ENTREGADO) {
            mostrarAlerta(Alert.AlertType.INFORMATION, "Aviso", "El pedido ya se encuentra entregado.");
            return;
        }
        EstadoPedido estadoAnterior = actual;
        if (actual == EstadoPedido.RECIBIDO) {
            seleccionado.setEstado(EstadoPedido.EN_HORNO);
        } else if (actual == EstadoPedido.EN_HORNO) {
            seleccionado.setEstado(EstadoPedido.LISTO_PARA_LA_ENTREGA);
        } else if (actual == EstadoPedido.LISTO_PARA_LA_ENTREGA) {
            seleccionado.setEstado(EstadoPedido.ENTREGADO);
        }

        try {
            productoDAO.actualizar(seleccionado);
            tblPedidos.refresh();
        }catch (NegocioException ex){
            seleccionado.setEstado(estadoAnterior);
            mostrarAlerta(Alert.AlertType.ERROR, "ERROR", "Error al actualizar el estado."+ ex.getMessage());
        }
    }

    public void onVerButtonClick(ActionEvent actionEvent) {
        Producto seleccionado = tblPedidos.getSelectionModel().getSelectedItem();

        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Aviso", "Seleccione un pedido para ver sus detalles.");
            return;
        }

        if (seleccionado instanceof Preparable) {
            Preparable p = (Preparable) seleccionado;
            mostrarAlerta(Alert.AlertType.INFORMATION, "Detalle / Comanda de Cocina", p.obtenerDetalleComanda());
        }
    }


    public void onBuscarButtonClick(ActionEvent actionEvent) {
        String texto = txtBuscar.getText().toLowerCase().trim();

        if (texto.isEmpty()) {
            tblPedidos.setItems(Navegacion.listaPedidos);
            return;
        }
        ObservableList<Producto> filtrados = FXCollections.observableArrayList();
        for (Producto p : Navegacion.listaPedidos) {
            String codigo = String.valueOf(p.getCodigo());
            String rut = p.getCliente().getRut().toLowerCase();
            String nombre = p.getCliente().getNombreCompleto().toLowerCase();

            if (codigo.contains(texto) || rut.contains(texto) || nombre.contains(texto)) {
                filtrados.add(p);
            }
        }
        tblPedidos.setItems(filtrados);
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }


}
