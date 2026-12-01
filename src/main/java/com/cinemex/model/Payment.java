package com.cinemex.model;

/**
 * Pago (UML Entrega 1). Solo SIMULA el resultado de la transacción:
 * no se conecta con bancos ni guarda datos de tarjetas.
 */
public class Payment {

    public static final String CARD = "CARD";
    public static final String PAYPAL = "PAYPAL";
    public static final String MOVIECARD = "MOVIECARD";

    public static final String APPROVED = "APPROVED";
    public static final String REJECTED = "REJECTED";

    private int idPayment;
    private String method;
    private double amount;
    private String status;

    /** UML: simularPago(medio, importe): boolean */
    public boolean simulatePayment(String method, double amount) {
        this.method = method;
        this.amount = amount;
        boolean approved = isValidMethod(method) && amount > 0;
        this.status = approved ? APPROVED : REJECTED;
        return approved;
    }

    /**
     * Sobrecarga (mismo nombre, distintos parámetros): además valida el dato
     * de pago que escribió el usuario. El dato NO se guarda en ningún lado.
     *  - CARD: 16 dígitos. Una tarjeta que termina en 0000 simula un rechazo.
     *  - PAYPAL: un correo válido.
     *  - MOVIECARD: 10 dígitos.
     */
    public boolean simulatePayment(String method, double amount, String paymentData) {
        if (!simulatePayment(method, amount)) {
            return false;
        }
        String data = paymentData == null ? "" : paymentData.replace(" ", "").trim();
        boolean approved;
        switch (method) {
            case CARD:
                approved = data.matches("\\d{16}") && !data.endsWith("0000");
                break;
            case PAYPAL:
                approved = data.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+");
                break;
            case MOVIECARD:
                approved = data.matches("\\d{10}");
                break;
            default:
                approved = false;
        }
        this.status = approved ? APPROVED : REJECTED;
        return approved;
    }

    private boolean isValidMethod(String method) {
        return CARD.equals(method) || PAYPAL.equals(method) || MOVIECARD.equals(method);
    }

    public static String displayName(String method) {
        switch (method) {
            case CARD: return "Tarjeta bancaria";
            case PAYPAL: return "PayPal";
            case MOVIECARD: return "MovieCard";
            default: return method;
        }
    }

    public int getIdPayment() { return idPayment; }
    public void setIdPayment(int idPayment) { this.idPayment = idPayment; }

    public String getMethod() { return method; }
    public void setMethod(String method) { this.method = method; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
