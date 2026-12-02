package com.cinemex.model;

public abstract class Ticket {
    public static final String ADULT = "ADULT";
    public static final String CHILD = "CHILD";
    public static final String SENIOR = "SENIOR";

    private int idTicket;
    private String type;
    private double price;
    private Seat seat;

    protected Ticket(String type, double price, Seat seat) {
        this.type = type;
        this.price = price;
        this.seat = seat;
    }

    public abstract double getBasePrice();

    public abstract String getDisplayName();

    public static Ticket create(String type, Seat seat) {
        switch (type) {
            case CHILD:
                return new ChildTicket(seat);
            case SENIOR:
                return new SeniorTicket(seat);
            case ADULT:
            default:
                return new AdultTicket(seat);
        }
    }

    public int getIdTicket() { return idTicket; }
    public void setIdTicket(int idTicket) { this.idTicket = idTicket; }

    public String getType() { return type; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public Seat getSeat() { return seat; }
    public void setSeat(Seat seat) { this.seat = seat; }

    @Override
    public String toString() {
        return getDisplayName() + " - " + (seat == null ? "" : seat.getLabel()) + " - $" + String.format("%.2f", price);
    }
}
