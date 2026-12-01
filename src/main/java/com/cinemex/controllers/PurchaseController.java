package com.cinemex.controllers;

import com.cinemex.model.AdultTicket;
import com.cinemex.model.ChildTicket;
import com.cinemex.model.Movie;
import com.cinemex.model.Payment;
import com.cinemex.model.Purchase;
import com.cinemex.model.Seat;
import com.cinemex.model.SeniorTicket;
import com.cinemex.model.Showtime;
import com.cinemex.model.Ticket;
import com.cinemex.repository.CinemaRepository;
import com.cinemex.repository.ShowtimeRepository;
import com.cinemex.service.AuthenticationService;
import com.cinemex.service.PurchaseService;
import com.cinemex.util.Alerts;
import com.cinemex.util.BackgroundTask;
import com.cinemex.util.Navigator;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.Tooltip;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Region;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Proceso de compra (RF06 a RF11 y RF18 a RF21):
 * función → asientos → boletos → pago simulado → confirmación.
 */
public class PurchaseController {

    @FXML private Label lblMovie;
    @FXML private TableView<Showtime> tvShowtimes;
    @FXML private TableColumn<Showtime, LocalDate> colDate;
    @FXML private TableColumn<Showtime, LocalTime> colTime;
    @FXML private TableColumn<Showtime, String> colCinema;
    @FXML private TableColumn<Showtime, String> colRoom;
    @FXML private TableColumn<Showtime, String> colLanguage;
    @FXML private TableColumn<Showtime, String> colFormat;
    @FXML private GridPane gpSeats;
    @FXML private Label lblSelectedSeats;
    @FXML private Spinner<Integer> spAdult;
    @FXML private Spinner<Integer> spChild;
    @FXML private Spinner<Integer> spSenior;
    @FXML private Label lblPrices;
    @FXML private Label lblTotal;
    @FXML private ComboBox<String> cbPaymentMethod;
    @FXML private TextField tfPaymentData;
    @FXML private Button btnConfirm;
    @FXML private Label lblMessage;

    private final ShowtimeRepository showtimeRepository = new ShowtimeRepository();
    private final CinemaRepository cinemaRepository = new CinemaRepository();
    private final PurchaseService purchaseService = new PurchaseService();

    private Movie movie;
    private Showtime selectedShowtime;
    private final List<Seat> selectedSeats = new ArrayList<>();

    // Nombres en pantalla y su código interno (mismo orden)
    private static final List<String> METHOD_LABELS = List.of("Tarjeta bancaria", "PayPal", "MovieCard");
    private static final List<String> METHOD_CODES = List.of(Payment.CARD, Payment.PAYPAL, Payment.MOVIECARD);

    @FXML
    private void initialize() {
        colDate.setCellValueFactory(new PropertyValueFactory<>("date"));
        colTime.setCellValueFactory(new PropertyValueFactory<>("time"));
        colCinema.setCellValueFactory(new PropertyValueFactory<>("cinemaName"));
        colRoom.setCellValueFactory(new PropertyValueFactory<>("roomName"));
        colLanguage.setCellValueFactory(new PropertyValueFactory<>("language"));
        colFormat.setCellValueFactory(new PropertyValueFactory<>("format"));

        tvShowtimes.getSelectionModel().selectedItemProperty().addListener((obs, oldValue, showtime) -> {
            if (showtime != null) {
                loadSeats(showtime);
            }
        });

        spAdult.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 10, 0));
        spChild.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 10, 0));
        spSenior.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 10, 0));
        spAdult.valueProperty().addListener((obs, o, n) -> updateSummary());
        spChild.valueProperty().addListener((obs, o, n) -> updateSummary());
        spSenior.valueProperty().addListener((obs, o, n) -> updateSummary());

        lblPrices.setText(String.format("Adulto $%.0f  ·  Menor $%.0f  ·  Mayor de 60 $%.0f",
                AdultTicket.PRICE, ChildTicket.PRICE, SeniorTicket.PRICE));

        cbPaymentMethod.setItems(FXCollections.observableArrayList(METHOD_LABELS));
        cbPaymentMethod.setOnAction(event -> updatePaymentPrompt());
        updateSummary();
    }

    /** La ficha de la película llama a este método. */
    public void setMovie(Movie movie) {
        this.movie = movie;
        lblMovie.setText(movie.getTitle() + "  ·  " + movie.getRating()
                + (movie.getDuration() > 0 ? "  ·  " + movie.getDuration() + " min" : ""));
        BackgroundTask.run(
                () -> showtimeRepository.findUpcomingByMovie(movie.getIdMovie()),
                showtimes -> {
                    tvShowtimes.setItems(FXCollections.observableArrayList(showtimes));
                    if (showtimes.isEmpty()) {
                        lblMessage.setText("Esta película no tiene funciones programadas de hoy en adelante.");
                    }
                },
                error -> Alerts.error("No se cargaron las funciones", BackgroundTask.friendlyMessage(error)));
    }

    /** Carga los asientos de la sala y cuáles ya están vendidos en esta función (RF08). */
    private void loadSeats(Showtime showtime) {
        selectedShowtime = showtime;
        selectedSeats.clear();
        gpSeats.getChildren().clear();
        BackgroundTask.run(
                () -> {
                    showtime.getRoom().setSeats(cinemaRepository.findSeatsByRoom(showtime.getRoom().getIdRoom()));
                    showtime.setOccupiedSeatIds(showtimeRepository.findOccupiedSeatIds(showtime.getIdShowtime()));
                    return showtime;
                },
                loaded -> drawSeatMap(loaded),
                error -> Alerts.error("No se cargaron los asientos", BackgroundTask.friendlyMessage(error)));
    }

    /** Columna donde va el pasillo (entre el asiento 6 y el 7). */
    private static final int AISLE_AFTER = 6;

    /**
     * Dibuja el mapa de la sala (RF09): cada asiento es un ToggleButton.
     * Las letras de fila van a los dos lados y hay un pasillo al centro.
     */
    private void drawSeatMap(Showtime showtime) {
        gpSeats.getChildren().clear();
        List<String> rows = new ArrayList<>();
        int maxNumber = 0;
        for (Seat seat : showtime.getRoom().getSeats()) {
            if (!rows.contains(seat.getRow())) {
                rows.add(seat.getRow());
            }
            maxNumber = Math.max(maxNumber, seat.getNumber());
        }
        int rightColumn = maxNumber + 2;   // +1 por el pasillo, +1 por la letra de la derecha
        for (int i = 0; i < rows.size(); i++) {
            gpSeats.add(rowLabel(rows.get(i)), 0, i);
            gpSeats.add(rowLabel(rows.get(i)), rightColumn, i);
        }
        Region aisle = new Region();
        aisle.setPrefWidth(18);
        gpSeats.add(aisle, AISLE_AFTER + 1, 0);

        for (Seat seat : showtime.getRoom().getSeats()) {
            ToggleButton button = new ToggleButton(String.valueOf(seat.getNumber()));
            button.getStyleClass().add("seat");
            String tip = "Fila " + seat.getRow() + ", asiento " + seat.getNumber();
            if ("ACCESSIBLE".equals(seat.getType())) {
                button.getStyleClass().add("seat-accessible");
                tip += " · para personas con discapacidad";
            }
            if (showtime.isOccupied(seat)) {
                button.setDisable(true);
                button.getStyleClass().add("seat-occupied");
                tip += " · ocupado";
            }
            button.setTooltip(new Tooltip(tip));
            button.setOnAction(event -> {
                if (button.isSelected()) {
                    selectedSeats.add(seat);
                } else {
                    selectedSeats.remove(seat);
                }
                syncTicketsWithSeats();
                updateSummary();
            });
            int column = seat.getNumber() <= AISLE_AFTER ? seat.getNumber() : seat.getNumber() + 1;
            gpSeats.add(button, column, rows.indexOf(seat.getRow()));
        }
        syncTicketsWithSeats();
        updateSummary();
    }

    private Label rowLabel(String row) {
        Label label = new Label(row);
        label.getStyleClass().add("seat-row-label");
        return label;
    }

    /** Actualiza asientos elegidos y total (RF11). */
    private void updateSummary() {
        List<String> labels = new ArrayList<>();
        for (Seat seat : selectedSeats) {
            labels.add(seat.getLabel());
        }
        lblSelectedSeats.setText(selectedSeats.isEmpty() ? "Toca los asientos verdes para elegirlos"
                : "Asientos: " + String.join(", ", labels));

        int tickets = totalTickets();
        double total = spAdult.getValue() * AdultTicket.PRICE
                + spChild.getValue() * ChildTicket.PRICE
                + spSenior.getValue() * SeniorTicket.PRICE;
        lblTotal.setText(String.format("Total: $%.2f", total));

        if (selectedSeats.isEmpty()) {
            lblMessage.setText("");
        } else if (tickets != selectedSeats.size()) {
            lblMessage.setText("Tienes " + selectedSeats.size() + " asiento(s) y " + tickets + " boleto(s). Deben ser iguales.");   // RN06
        } else {
            lblMessage.setText("");
        }
    }

    /**
     * Para que sea más fácil: al elegir o quitar un asiento, ajusta solo el
     * número de boletos (primero Adulto). El usuario puede cambiar después
     * cuántos son de Menor o de Mayor de 60.
     */
    private void syncTicketsWithSeats() {
        int difference = selectedSeats.size() - totalTickets();
        if (difference > 0) {
            spAdult.getValueFactory().setValue(spAdult.getValue() + difference);
            return;
        }
        int toRemove = -difference;
        for (Spinner<Integer> spinner : List.of(spAdult, spChild, spSenior)) {
            int remove = Math.min(toRemove, spinner.getValue());
            spinner.getValueFactory().setValue(spinner.getValue() - remove);
            toRemove -= remove;
        }
    }

    private int totalTickets() {
        return spAdult.getValue() + spChild.getValue() + spSenior.getValue();
    }

    private void updatePaymentPrompt() {
        int index = cbPaymentMethod.getSelectionModel().getSelectedIndex();
        if (index == 0) {
            tfPaymentData.setPromptText("16 dígitos · prueba: 4111 1111 1111 1111");
        } else if (index == 1) {
            tfPaymentData.setPromptText("Correo de PayPal");
        } else if (index == 2) {
            tfPaymentData.setPromptText("Número de MovieCard (10 dígitos)");
        }
        tfPaymentData.clear();
    }

    @FXML
    private void handleConfirm() {
        if (selectedShowtime == null) {
            Alerts.warning("Compra", "Selecciona una función.");
            return;
        }
        if (selectedSeats.isEmpty() || totalTickets() != selectedSeats.size()) {
            Alerts.warning("Compra", "Selecciona tus asientos y el mismo número de boletos.");
            return;
        }
        int methodIndex = cbPaymentMethod.getSelectionModel().getSelectedIndex();
        if (methodIndex < 0) {
            Alerts.warning("Compra", "Selecciona un medio de pago.");
            return;
        }

        // Revisa el formato del dato de pago antes de intentar pagar (mensajes más claros)
        String formatError = checkPaymentData(methodIndex, tfPaymentData.getText());
        if (formatError != null) {
            Alerts.warning("Dato de pago", formatError);
            return;
        }

        // Crea la compra con un boleto por asiento (RN06)
        Purchase purchase = new Purchase(AuthenticationService.getCurrentUser(), selectedShowtime);
        int index = 0;
        for (int i = 0; i < spAdult.getValue(); i++) {
            purchase.addTicket(new AdultTicket(selectedSeats.get(index++)));
        }
        for (int i = 0; i < spChild.getValue(); i++) {
            purchase.addTicket(new ChildTicket(selectedSeats.get(index++)));
        }
        for (int i = 0; i < spSenior.getValue(); i++) {
            purchase.addTicket(new SeniorTicket(selectedSeats.get(index++)));
        }

        String method = METHOD_CODES.get(methodIndex);
        String paymentData = tfPaymentData.getText();
        btnConfirm.setDisable(true);
        BackgroundTask.run(
                () -> purchaseService.confirmPurchase(purchase, method, paymentData),
                result -> {
                    btnConfirm.setDisable(false);
                    if (result.isSuccess()) {
                        Alerts.info("Compra confirmada", result.getMessage() + "\n\n" + buildSummary(purchase));
                        Navigator.goTo("account.fxml", "Cinemex Loop - Mi cuenta");
                    } else {
                        Alerts.warning("Compra no realizada", result.getMessage());
                        loadSeats(selectedShowtime);   // refresca por si alguien más compró
                    }
                },
                error -> {
                    btnConfirm.setDisable(false);
                    Alerts.error("No se pudo completar la compra", BackgroundTask.friendlyMessage(error));
                    loadSeats(selectedShowtime);
                });
    }

    /** Devuelve qué está mal en el dato de pago, o null si el formato es correcto. */
    private String checkPaymentData(int methodIndex, String data) {
        String value = data == null ? "" : data.replace(" ", "").trim();
        if (value.isEmpty()) {
            return "Escribe el dato de pago.";
        }
        if (methodIndex == 0 && !value.matches("\\d{16}")) {
            return "El número de tarjeta debe tener 16 dígitos (llevas " + value.length() + ").\n"
                    + "Para probar usa: 4111 1111 1111 1111";
        }
        if (methodIndex == 1 && !value.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
            return "Escribe un correo de PayPal válido, por ejemplo: nombre@correo.com";
        }
        if (methodIndex == 2 && !value.matches("\\d{10}")) {
            return "El número de MovieCard debe tener 10 dígitos.";
        }
        return null;
    }

    /** RF21: resumen con película, cine, función, asientos, boletos y total. */
    private String buildSummary(Purchase purchase) {
        StringBuilder text = new StringBuilder();
        text.append("Película: ").append(movie.getTitle()).append("\n");
        text.append("Cine: ").append(selectedShowtime.getCinemaName()).append(" - ").append(selectedShowtime.getRoomName()).append("\n");
        text.append("Función: ").append(selectedShowtime.getDate()).append(" ").append(selectedShowtime.getTime())
                .append(" (").append(selectedShowtime.getLanguage()).append(", ").append(selectedShowtime.getFormat()).append(")\n");
        text.append("Boletos:\n");
        for (Ticket ticket : purchase.getTickets()) {
            text.append("  • ").append(ticket).append("\n");
        }
        text.append(String.format("Total pagado: $%.2f con %s", purchase.getTotal(),
                Payment.displayName(purchase.getPayment().getMethod())));
        return text.toString();
    }

    @FXML
    private void handleBack() {
        Navigator.goTo("billboard.fxml", "Cinemex - Cartelera");
    }
}
