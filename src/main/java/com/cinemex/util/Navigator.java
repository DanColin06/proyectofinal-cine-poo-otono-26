package com.cinemex.util;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

/**
 * Cambia de pantalla dentro de la misma ventana.
 * Carga el FXML desde /views (src/main/resources/views) y devuelve su
 * controlador para poder pasarle datos (por ejemplo, la película elegida).
 */
public final class Navigator {

    private static Stage stage;
    private static Scene scene;

    private Navigator() {
    }

    public static void init(Stage mainStage) {
        stage = mainStage;
    }

    public static <T> T goTo(String fxmlName, String title) {
        URL resource = Navigator.class.getResource("/views/" + fxmlName);
        if (resource == null) {
            Alerts.error("Error", "No se encontró la vista /views/" + fxmlName);
            return null;
        }
        try {
            FXMLLoader loader = new FXMLLoader(resource);
            Parent root = loader.load();
            if (scene == null) {
                scene = new Scene(root, 1180, 760);
                URL css = Navigator.class.getResource("/css/styles.css");
                if (css != null) {
                    scene.getStylesheets().add(css.toExternalForm());
                }
                stage.setScene(scene);
            } else {
                scene.setRoot(root);
            }
            stage.setTitle(title);
            return loader.getController();
        } catch (IOException e) {
            e.printStackTrace();
            Throwable cause = e.getCause() != null ? e.getCause() : e;
            Alerts.error("Error al abrir la pantalla", fxmlName + ": " + cause.getMessage());
            return null;
        }
    }
}
