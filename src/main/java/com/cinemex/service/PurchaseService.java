package com.cinemex.service;

import com.cinemex.model.Payment;
import com.cinemex.model.Purchase;
import com.cinemex.model.Showtime;
import com.cinemex.repository.PurchaseRepository;
import com.cinemex.repository.ShowtimeRepository;

import java.sql.SQLException;

public class PurchaseService {
    private final AuthenticationService authService = new AuthenticationService();
    private final ShowtimeRepository showtimeRepository = new ShowtimeRepository();
    private final PurchaseRepository purchaseRepository = new PurchaseRepository();

    public static class Result {
        private final boolean success;
        private final String message;

        public Result(boolean success, String message) {
            this.success = success;
            this.message = message;
        }

        public boolean isSuccess() { return success; }
        public String getMessage() { return message; }
    }

    public Result confirmPurchase(Purchase purchase, String method, String paymentData) throws SQLException {
        if (!authService.verifySession()) {
            return new Result(false, "Debes iniciar sesión para comprar boletos.");
        }

        if (!purchase.isValid()) {
            return new Result(false, "Selecciona al menos un asiento y el mismo número de boletos.");
        }

        Showtime showtime = purchase.getShowtime();
        showtime.setOccupiedSeatIds(showtimeRepository.findOccupiedSeatIds(showtime.getIdShowtime()));
        if (!showtime.validateAvailability(purchase.getSeats())) {
            return new Result(false, "Alguno de tus asientos ya fue vendido. Elige otros.");
        }

        double total = purchase.calculateTotal();

        Payment payment = new Payment();
        boolean approved = payment.simulatePayment(method, total, paymentData);
        purchase.setPayment(payment);
        if (!approved) {
            purchase.reject();
            return new Result(false, "Pago rechazado. Revisa los datos de " + Payment.displayName(method) + ".");
        }

        purchase.confirm();
        purchaseRepository.save(purchase);
        return new Result(true, "¡Compra confirmada! Folio #" + purchase.getIdPurchase());
    }
}
