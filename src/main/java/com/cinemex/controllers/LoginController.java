package com.cinemex.controllers;

import com.cinemex.service.AuthenticationService;
import com.cinemex.util.Alerts;
import com.cinemex.util.BackgroundTask;
import com.cinemex.util.Navigator;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

/**
 * Pantalla de inicio de sesión (Cinemex Loop). RF13, RF14, RF15.
 */
public class LoginController {

    @FXML private TextField tfEmail;
    @FXML private PasswordField pfPassword;
    @FXML private Button btnLogin;
    @FXML private Label lblMessage;

    private final AuthenticationService authService = new AuthenticationService();

    @FXML
    private void handleLogin() {
        String email = tfEmail.getText();
        String password = pfPassword.getText();
        if (email.isBlank() || password.isEmpty()) {
            lblMessage.setText("Escribe tu correo y tu contraseña.");
            return;
        }
        btnLogin.setDisable(true);
        lblMessage.setText("Validando...");

        // La consulta a MySQL se hace en segundo plano para no congelar la ventana
        BackgroundTask.run(
                () -> authService.login(email, password),
                success -> {
                    btnLogin.setDisable(false);
                    if (success) {
                        Navigator.goTo("billboard.fxml", "Cinemex - Cartelera");
                    } else {
                        // RF15: credenciales incorrectas
                        lblMessage.setText("Correo o contraseña incorrectos, o la cuenta está desactivada.");
                        pfPassword.clear();
                    }
                },
                error -> {
                    btnLogin.setDisable(false);
                    lblMessage.setText("");
                    Alerts.error("No se pudo iniciar sesión", BackgroundTask.friendlyMessage(error));
                });
    }

    @FXML
    private void handleGoToRegister() {
        Navigator.goTo("register.fxml", "Cinemex Loop - Registro");
    }

    /** Los visitantes pueden ver la cartelera sin iniciar sesión (RN03). */
    @FXML
    private void handleGuest() {
        authService.logout();
        Navigator.goTo("billboard.fxml", "Cinemex - Cartelera");
    }
}
