package com.cinemex;

import com.cinemex.util.Navigator;
import javafx.application.Application;
import javafx.scene.image.Image;
import javafx.stage.Stage;

/**
 * Clase principal (igual que en el ejemplo de clase: extiende Application).
 * Abre la ventana con la pantalla de inicio de sesión.
 * Ejecutar con:  mvn clean javafx:run
 */
public class Main extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        stage.setMinWidth(1000);
        stage.setMinHeight(680);
        // Ícono propio de la app (diseño original, no es el logotipo de Cinemex)
        var icon = Main.class.getResourceAsStream("/images/app-icon.png");
        if (icon != null) {
            stage.getIcons().add(new Image(icon));
        }
        Navigator.init(stage);
        Navigator.goTo("login.fxml", "Cinemex - Iniciar sesión");
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
