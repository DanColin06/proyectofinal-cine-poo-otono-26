package com.cinemex.model;

/**
 * Boleto (UML Entrega 1): idTicket, type, price, seat.
 *
 * Cambio en la Entrega 2: ahora es una clase ABSTRACTA con tres clases hijas
 * (AdultTicket, ChildTicket, SeniorTicket), los mismos tipos de boleto que
 * observamos en Cinemex. Cada hija sobrescribe getBasePrice() (@Override),
 * así Purchase.calculateTotal() suma boletos sin saber de qué tipo son
 * (POLIMORFISMO). Los atributos del diseño original se conservan.
 */
public abstract class Ticket {

    public static final String ADULT = "ADULT";
    public static final String CHILD = "CHILD";
    public static final String SENIOR = "SENIOR";

    private int idTicket;
    private String type;
    private double price;
    private Seat seat;

    /** Las clases hijas llaman a este constructor con super(...). */
    protected Ticket(String type, double price, Seat seat) {
        this.type = type;
        this.price = price;
        this.seat = seat;
    }

    /** Cada tipo de boleto define su propio precio. */
    public abstract double getBasePrice();

    /** Nombre en español para mostrar en pantalla. */
    public abstract String getDisplayName();

    /** Crea el boleto correcto según el tipo (lo usa el repositorio al leer de MySQL). */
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
