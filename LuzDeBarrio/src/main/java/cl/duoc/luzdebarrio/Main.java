package cl.duoc.luzdebarrio;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class Main extends Application {

    @Override
    public void start(Stage stage) throws IOException {

        FXMLLoader loader = new FXMLLoader(
                Main.class.getResource(
                        "/cl/duoc/luzdebarrio/principal.fxml"
                )
        );

        Scene scene = new Scene(loader.load());

        stage.setTitle("Estudio Fotográfico Luz de Barrio");
        stage.setScene(scene);
        stage.setMinWidth(900);
        stage.setMinHeight(600);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}