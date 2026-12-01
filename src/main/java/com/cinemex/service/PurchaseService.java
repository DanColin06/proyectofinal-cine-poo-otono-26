package com.cinemex.service;

import com.cinemex.model.Payment;
import com.cinemex.model.Purchase;
import com.cinemex.model.Showtime;
import com.cinemex.repository.PurchaseRepository;
import com.cinemex.repository.ShowtimeRepository;

import java.sql.SQLException;

/**
 * Coordina el proceso de compra siguiendo el diagrama de secuencia
 * de la Entrega 1:
 *   1) verificar sesión (RN03)
 *   2) volver a validar la disponibilidad de asientos (RN05)
 *   3) calcular el total (RN07)
 *   4) simular el pago (RN08)
 *   5) confirmar y guardar la compra (RN09)
 */
public class PurchaseService {

    private final AuthenticationService authService = new AuthenticationService();
    private final ShowtimeRepository showtimeRepository = new ShowtimeRepository();
    private final PurchaseRepository purchaseRepository = new PurchaseRepository();

    /** Resultado de la compra para mostrarlo en la pantalla. */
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
        // 1) RN03: sesión válida
        if (!authService.verifySession()) {
            return new Result(false, "Debes iniciar sesión para comprar boletos.");
        }
        // RN06: al menos un boleto y sin asientos repetidos
        if (!purchase.isValid()) {
            return new Result(false, "Selecciona al menos un asiento y el mismo número de boletos.");
        }

        // 2) RN05: volver a consultar los asientos ocupados justo antes de confirmar
        Showtime showtime = purchase.getShowtime();
        showtime.setOccupiedSeatIds(showtimeRepository.findOccupiedSeatIds(showtime.getIdShowtime()));
        if (!showtime.validateAvailability(purchase.getSeats())) {
            return new Result(false, "Alguno de tus asientos ya fue vendido. Elige otros.");
        }

        // 3) RN07: total
        double total = purchase.calculateTotal();

        // 4) RN08: simular el pago
        Payment payment = new Payment();
        boolean approved = payment.simulatePayment(method, total, paymentData);
        purchase.setPayment(payment);
        if (!approved) {
            purchase.reject();
            return new Result(false, "Pago rechazado. Revisa los datos de " + Payment.displayName(method) + ".");
        }

        // 5) Confirmar y guardar (RN09). La BD vuelve a proteger el asiento con su llave única.
        purchase.confirm();
        purchaseRepository.save(purchase);
        return new Result(true, "¡Compra confirmada! Folio #" + purchase.getIdPurchase());
    }
}
