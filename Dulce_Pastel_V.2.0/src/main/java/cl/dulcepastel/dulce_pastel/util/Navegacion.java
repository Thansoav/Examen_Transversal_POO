package cl.dulcepastel.dulce_pastel.util;

import cl.dulcepastel.dulce_pastel.App;
import cl.dulcepastel.dulce_pastel.model.Cliente;
import cl.dulcepastel.dulce_pastel.model.Producto;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.stage.Stage;

import java.io.IOException;

public class Navegacion {
    public static ObservableList<Producto> listaPedidos = FXCollections.observableArrayList();
    public static ObservableList<Cliente> listaClientes = FXCollections.observableArrayList();
    public static Producto pedidoAEditar = null;


    public  static void cambiarVista(ActionEvent actionEvent, String archvioFxml, String titulo ) throws IOException {
        Parent root = FXMLLoader.load(App.class.getResource(archvioFxml));
        Stage stage = (Stage) ((Node)actionEvent.getSource())
                .getScene()
                .getWindow();
        stage.getScene().setRoot(root);
        stage.sizeToScene();
        stage.setTitle(titulo);
        stage.show();

    }
}
