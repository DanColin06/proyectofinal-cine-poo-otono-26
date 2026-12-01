package com.cinemex.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Compra (UML Entrega 1).
 * Se asocia con una sola función y contiene uno o varios boletos (RN06).
 */
public class Purchase {

    public static final String PENDING = "PENDING";
    public static final String CONFIRMED = "CONFIRMED";
    public static final String REJECTED = "REJECTED";

    private int idPurchase;
    private LocalDate date;
    private double total;
    private String status;
    private User user;
    private Showtime showtime;
    private List<Ticket> tickets = new ArrayList<>();
    private Payment payment;

    /** UML: Compra(usuario, funcion) */
    public Purchase(User user, Showtime showtime) {
        this.user = user;
        this.showtime = showtime;
        this.date = LocalDate.now();
        this.status = PENDING;
    }

    /**
     * UML: agregarBoleto(boleto): void.
     * RN06: cada boleto debe tener un asiento diferente.
     */
    public void addTicket(Ticket ticket) {
        for (Ticket t : tickets) {
            if (t.getSeat().getIdSeat() == ticket.getSeat().getIdSeat()) {
                throw new IllegalArgumentException("El asiento " + ticket.getSeat().getLabel() + " ya está en la compra.");
            }
        }
        tickets.add(ticket);
    }

    /**
     * UML: calcularTotal(): double. RN07.
     * Polimorfismo: cada boleto sabe su propio precio.
     */
    public double calculateTotal() {
        double sum = 0;
        for (Ticket ticket : tickets) {
            sum += ticket.getPrice();
        }
        total = sum;
        return total;
    }

    /** RN06: al menos un boleto y sin asientos repetidos. */
    public boolean isValid() {
        if (tickets.isEmpty()) {
            return false;
        }
        Set<Integer> ids = new HashSet<>();
        for (Ticket t : tickets) {
            if (!ids.add(t.getSeat().getIdSeat())) {
                return false;
            }
        }
        return true;
    }

    /** UML: confirmar(): void. RN08: solo con pago aprobado. */
    public void confirm() {
        if (payment == null || !Payment.APPROVED.equals(payment.getStatus())) {
            throw new IllegalStateException("La compra solo se confirma con un pago aprobado.");
        }
        status = CONFIRMED;
    }

    /** UML: rechazar(): void */
    public void reject() {
        status = REJECTED;
    }

    /** Lista de asientos de la compra, por ejemplo "C5, C6". */
    public String getSeatsText() {
        List<String> labels = new ArrayList<>();
        for (Ticket t : tickets) {
            labels.add(t.getSeat().getLabel());
        }
        return String.join(", ", labels);
    }

    public List<Seat> getSeats() {
        List<Seat> seats = new ArrayList<>();
        for (Ticket t : tickets) {
            seats.add(t.getSeat());
        }
        return seats;
    }

    public int getIdPurchase() { return idPurchase; }
    public void setIdPurchase(int idPurchase) { this.idPurchase = idPurchase; }

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public double getTotal() { return total; }
    public void setTotal(double total) { this.total = total; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public Showtime getShowtime() { return showtime; }
    public void setShowtime(Showtime showtime) { this.showtime = showtime; }

    public List<Ticket> getTickets() { return tickets; }

    public Payment getPayment() { return payment; }
    public void setPayment(Payment payment) { this.payment = payment; }

    // ----- Getters de apoyo para el historial (TableView) -----

    public String getMovieTitle() {
        return showtime == null ? "" : showtime.getMovieTitle();
    }

    public String getShowtimeText() {
        return showtime == null ? "" : showtime.getDate() + " " + showtime.getTime();
    }

    public String getCinemaName() {
        return showtime == null ? "" : showtime.getCinemaName() + " - " + showtime.getRoomName();
    }

    public String getStatusText() {
        switch (status) {
            case CONFIRMED: return "Confirmada";
            case REJECTED: return "Rechazada";
            default: return "Pendiente";
        }
    }
}
