package com.cinemex.controllers;

import com.cinemex.model.Account;
import com.cinemex.model.User;
import com.cinemex.service.AuthenticationService;
import com.cinemex.util.Alerts;
import com.cinemex.util.BackgroundTask;
import com.cinemex.util.Navigator;
import com.cinemex.util.PasswordUtils;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.time.LocalDate;

/**
 * Registro de usuarios en Cinemex Loop (RF12, RN01).
 * Todos los registros nuevos son CLIENTES; el admin viene de data.sql
 * o lo asigna otro admin desde su panel.
 */
public class RegisterController {

    @FXML private TextField tfFirstNames;
    @FXML private TextField tfLastNames;
    @FXML private TextField tfEmail;
    @FXML private TextField tfPhone;
    @FXML private DatePicker dpBirthDate;
    @FXML private PasswordField pfPassword;
    @FXML private PasswordField pfConfirm;
    @FXML private CheckBox chkTerms;
    @FXML private Button btnRegister;
    @FXML private Label lblMessage;

    private final AuthenticationService authService = new AuthenticationService();

    @FXML
    private void handleRegister() {
        String error = validate();
        if (error != null) {
            lblMessage.setText(error);
            return;
        }
        User user = new User(tfFirstNames.getText().trim(), tfLastNames.getText().trim(),
                tfPhone.getText().trim(), dpBirthDate.getValue());
        Account account = Account.create(tfEmail.getText(), pfPassword.getText());

        btnRegister.setDisable(true);
        BackgroundTask.run(
                () -> authService.registerUser(user, account),
                registered -> {
                    btnRegister.setDisable(false);
                    if (registered) {
                        Alerts.info("Registro exitoso", "Tu cuenta se creó correctamente. Ahora inicia sesión.");
                        Navigator.goTo("login.fxml", "Cinemex - Iniciar sesión");
                    } else {
                        lblMessage.setText("Ya existe una cuenta con ese correo.");   // RN01
                    }
                },
                err -> {
                    btnRegister.setDisable(false);
                    Alerts.error("No se pudo registrar", BackgroundTask.friendlyMessage(err));
                });
    }

    /** Devuelve el primer error encontrado o null si todo está bien. */
    private String validate() {
        if (tfFirstNames.getText().isBlank() || tfLastNames.getText().isBlank()) {
            return "Escribe tu nombre y tus apellidos.";
        }
        if (!tfEmail.getText().trim().matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
            return "Escribe un correo electrónico válido.";
        }
        if (!tfPhone.getText().trim().matches("\\d{10}")) {
            return "El teléfono debe tener 10 dígitos.";
        }
        LocalDate birth = dpBirthDate.getValue();
        if (birth == null || birth.isAfter(LocalDate.now())) {
            return "Selecciona una fecha de nacimiento válida.";
        }
        if (!PasswordUtils.isStrong(pfPassword.getText())) {
            return "La contraseña debe tener al menos 8 caracteres, con letras y números.";
        }
        if (!pfPassword.getText().equals(pfConfirm.getText())) {
            return "Las contraseñas no coinciden.";
        }
        if (!chkTerms.isSelected()) {
            return "Debes aceptar los términos y el aviso de privacidad.";
        }
        return null;
    }

    @FXML
    private void handleBack() {
        Navigator.goTo("login.fxml", "Cinemex - Iniciar sesión");
    }
}
