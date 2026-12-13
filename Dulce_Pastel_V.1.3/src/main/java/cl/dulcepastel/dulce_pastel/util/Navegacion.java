package cl.dulcepastel.dulce_pastel.util;

import cl.dulcepastel.dulce_pastel.App;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.stage.Stage;

import java.io.IOException;

public class Navegacion {

    public  static void cambiarVista(ActionEvent actionEvent, String archvioFxml, String titulo ) throws IOException {
        Parent root = FXMLLoader.load(App.class.getResource(archvioFxml));
        Stage stage = (Stage) ((Node)actionEvent.getSource())
                .getScene()
                .getWindow();
        stage.getScene().setRoot(root);
        stage.setTitle(titulo);
        stage.show();

    }
}
