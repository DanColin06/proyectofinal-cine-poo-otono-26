package com.cinemex.model;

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
