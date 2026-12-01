package com.cinemex.model;

/** Boleto de adulto. Hereda de Ticket. */
public class AdultTicket extends Ticket {

    public static final double PRICE = 85.0;

    public AdultTicket(Seat seat) {
        super(ADULT, PRICE, seat);
    }

    @Override
    public double getBasePrice() {
        return PRICE;
    }

    @Override
    public String getDisplayName() {
        return "Adulto";
    }
}
