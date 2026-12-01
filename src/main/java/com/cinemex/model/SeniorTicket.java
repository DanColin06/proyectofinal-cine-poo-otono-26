package com.cinemex.model;

/** Boleto para mayores de 60 años. Hereda de Ticket. */
public class SeniorTicket extends Ticket {

    public static final double PRICE = 60.0;

    public SeniorTicket(Seat seat) {
        super(SENIOR, PRICE, seat);
    }

    @Override
    public double getBasePrice() {
        return PRICE;
    }

    @Override
    public String getDisplayName() {
        return "Mayor de 60";
    }
}
