//Se activara la aplicacion

package org.example.testvisualcoworkingnodoone;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Objects;

public class HelloApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(
                HelloApplication.class.getResource("coworking-view.fxml")
        );
        Parent root = fxmlLoader.load();

        // Sin ancho/alto fijos: se adapta al tamaño exacto del FXML
        Scene scene = new Scene(root);
        scene.getStylesheets().add(
                Objects.requireNonNull(HelloApplication.class.getResource("estilos.css")).toExternalForm()
        );

        stage.setTitle("Coworking Nodo");
        stage.setScene(scene);
        stage.sizeToScene();
        stage.setResizable(false);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}