package cl.duoc.serviciostecnicos;

import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class Application extends javafx.application.Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(Application.class.getResource("servicios-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load());
        stage.setTitle("SERVICIOS TECNICOS 1.0");
        stage.setScene(scene);
        stage.show();
    }
}
