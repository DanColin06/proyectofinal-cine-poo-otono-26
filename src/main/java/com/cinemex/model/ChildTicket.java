package com.cinemex.model;

/** Boleto de menor. Hereda de Ticket. */
public class ChildTicket extends Ticket {

    public static final double PRICE = 65.0;

    public ChildTicket(Seat seat) {
        super(CHILD, PRICE, seat);
    }

    @Override
    public double getBasePrice() {
        return PRICE;
    }

    @Override
    public String getDisplayName() {
        return "Menor";
    }
}
