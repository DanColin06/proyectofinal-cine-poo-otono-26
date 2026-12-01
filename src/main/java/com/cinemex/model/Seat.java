package com.cinemex.model;

/**
 * Asiento (UML Entrega 1). Se identifica por fila y número dentro de una sala.
 * Su disponibilidad NO se guarda aquí: depende de la función (RN05).
 */
public class Seat {

    private int idSeat;
    private String row;
    private int number;
    private String type;   // STANDARD o ACCESSIBLE

    public Seat(int idSeat, String row, int number, String type) {
        this.idSeat = idSeat;
        this.row = row;
        this.number = number;
        this.type = type;
    }

    /** Ejemplo: "C7". */
    public String getLabel() {
        return row + number;
    }

    public int getIdSeat() { return idSeat; }
    public void setIdSeat(int idSeat) { this.idSeat = idSeat; }

    public String getRow() { return row; }
    public void setRow(String row) { this.row = row; }

    public int getNumber() { return number; }
    public void setNumber(int number) { this.number = number; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    @Override
    public String toString() {
        return getLabel();
    }
}
