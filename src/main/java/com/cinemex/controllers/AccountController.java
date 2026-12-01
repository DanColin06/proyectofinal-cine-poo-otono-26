package com.cinemex.controllers;

import com.cinemex.model.Purchase;
import com.cinemex.model.User;
import com.cinemex.repository.PurchaseRepository;
import com.cinemex.repository.UserRepository;
import com.cinemex.service.AuthenticationService;
import com.cinemex.util.Alerts;
import com.cinemex.util.BackgroundTask;
import com.cinemex.util.Navigator;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

import java.time.LocalDate;

/**
 * Mi cuenta (RF16, RF17): consultar y editar datos, cambiar contraseña,
 * ver el historial de compras, cancelar una compra y eliminar la cuenta.
 */
public class AccountController {

    @FXML private Label lblEmail;
    @FXML private Label lblRole;
    @FXML private TextField tfFirstNames;
    @FXML private TextField tfLastNames;
    @FXML private TextField tfPhone;
    @FXML private DatePicker dpBirthDate;
    @FXML private PasswordField pfCurrentPassword;
    @FXML private PasswordField pfNewPassword;
    @FXML private TableView<Purchase> tvPurchases;
    @FXML private TableColumn<Purchase, Integer> colFolio;
    @FXML private TableColumn<Purchase, String> colMovie;
    @FXML private TableColumn<Purchase, String> colShowtime;
    @FXML private TableColumn<Purchase, String> colCinema;
    @FXML private TableColumn<Purchase, String> colSeats;
    @FXML private TableColumn<Purchase, Double> colTotal;
    @FXML private TableColumn<Purchase, String> colStatus;

    private final UserRepository userRepository = new UserRepository();
    private final PurchaseRepository purchaseRepository = new PurchaseRepository();
    private final AuthenticationService authService = new AuthenticationService();
    private User user;

    @FXML
    private void initialize() {
        user = AuthenticationService.getCurrentUser();
        if (user == null) {
            // Sin sesión no hay cuenta que mostrar (el botón "Mi cuenta" solo aparece con sesión)
            return;
        }
        colFolio.setCellValueFactory(new PropertyValueFactory<>("idPurchase"));
        colMovie.setCellValueFactory(new PropertyValueFactory<>("movieTitle"));
        colShowtime.setCellValueFactory(new PropertyValueFactory<>("showtimeText"));
        colCinema.setCellValueFactory(new PropertyValueFactory<>("cinemaName"));
        colSeats.setCellValueFactory(new PropertyValueFactory<>("seatsText"));
        colTotal.setCellValueFactory(new PropertyValueFactory<>("total"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("statusText"));

        showUserData();
        loadPurchases();
    }

    private void showUserData() {
        lblEmail.setText(user.getEmail());
        lblRole.setText(user.isAdmin() ? "Administrador" : "Cliente Cinemex Loop");
        tfFirstNames.setText(user.getFirstNames());
        tfLastNames.setText(user.getLastNames());
        tfPhone.setText(user.getPhone());
        dpBirthDate.setValue(user.getBirthDate());
    }

    private void loadPurchases() {
        BackgroundTask.run(
                () -> purchaseRepository.findByUser(user),
                purchases -> tvPurchases.setItems(FXCollections.observableArrayList(purchases)),
                error -> Alerts.error("No se cargó el historial", BackgroundTask.friendlyMessage(error)));
    }

    /** UPDATE de datos personales. */
    @FXML
    private void handleSaveData() {
        if (tfFirstNames.getText().isBlank() || tfLastNames.getText().isBlank()) {
            Alerts.warning("Datos", "El nombre y los apellidos son obligatorios.");
            return;
        }
        if (!tfPhone.getText().trim().matches("\\d{10}")) {
            Alerts.warning("Datos", "El teléfono debe tener 10 dígitos.");
            return;
        }
        LocalDate birth = dpBirthDate.getValue();
        if (birth != null && birth.isAfter(LocalDate.now())) {
            Alerts.warning("Datos", "La fecha de nacimiento no puede ser futura.");
            return;
        }
        user.setFirstNames(tfFirstNames.getText().trim());
        user.setLastNames(tfLastNames.getText().trim());
        user.setPhone(tfPhone.getText().trim());
        user.setBirthDate(birth);
        BackgroundTask.run(
                () -> {
                    userRepository.update(user);
                    return true;
                },
                ok -> Alerts.info("Datos guardados", "Tus datos se actualizaron correctamente."),
                error -> Alerts.error("No se guardaron los datos", BackgroundTask.friendlyMessage(error)));
    }

    @FXML
    private void handleChangePassword() {
        String current = pfCurrentPassword.getText();
        String next = pfNewPassword.getText();
        BackgroundTask.run(
                () -> authService.changePassword(current, next),
                changed -> {
                    pfCurrentPassword.clear();
                    pfNewPassword.clear();
                    if (changed) {
                        Alerts.info("Contraseña", "Tu contraseña se cambió correctamente.");
                    } else {
                        Alerts.warning("Contraseña", "La contraseña actual es incorrecta o la nueva no cumple las reglas "
                                + "(mínimo 8 caracteres, con letras y números).");
                    }
                },
                error -> Alerts.error("Contraseña", BackgroundTask.friendlyMessage(error)));
    }

    /** DELETE de una compra: solo si la función todavía no ocurre. Libera los asientos. */
    @FXML
    private void handleCancelPurchase() {
        Purchase purchase = tvPurchases.getSelectionModel().getSelectedItem();
        if (purchase == null) {
            Alerts.warning("Cancelar compra", "Selecciona una compra de la tabla.");
            return;
        }
        if (purchase.getShowtime().getDate().isBefore(LocalDate.now())) {
            Alerts.warning("Cancelar compra", "No se puede cancelar una compra de una función que ya pasó.");
            return;
        }
        if (!Alerts.confirm("Cancelar compra", "¿Cancelar la compra #" + purchase.getIdPurchase()
                + " de " + purchase.getMovieTitle() + "? Los asientos se liberarán.")) {
            return;
        }
        BackgroundTask.run(
                () -> {
                    purchaseRepository.delete(purchase.getIdPurchase());
                    return true;
                },
                ok -> {
                    Alerts.info("Compra cancelada", "La compra se canceló.");
                    loadPurchases();
                },
                error -> Alerts.error("No se pudo cancelar", BackgroundTask.friendlyMessage(error)));
    }

    /** DELETE de la cuenta (con sus compras). */
    @FXML
    private void handleDeleteAccount() {
        if (!Alerts.confirm("Eliminar cuenta", "¿Seguro que quieres eliminar tu cuenta? "
                + "Se borrarán también tus compras. Esta acción no se puede deshacer.")) {
            return;
        }
        BackgroundTask.run(
                () -> {
                    userRepository.delete(user.getIdUser());
                    return true;
                },
                ok -> {
                    authService.logout();
                    Alerts.info("Cuenta eliminada", "Tu cuenta se eliminó.");
                    Navigator.goTo("login.fxml", "Cinemex - Iniciar sesión");
                },
                error -> Alerts.error("No se pudo eliminar", BackgroundTask.friendlyMessage(error)));
    }

    /** RF17 / RN10 */
    @FXML
    private void handleLogout() {
        authService.logout();
        Navigator.goTo("login.fxml", "Cinemex - Iniciar sesión");
    }

    @FXML
    private void handleBack() {
        Navigator.goTo("billboard.fxml", "Cinemex - Cartelera");
    }
}
