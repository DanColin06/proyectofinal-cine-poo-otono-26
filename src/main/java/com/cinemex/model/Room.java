package com.cinemex.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Sala (UML Entrega 1). Pertenece a un cine y contiene asientos.
 */
public class Room {

    private int idRoom;
    private int number;
    private Cinema cinema;
    private List<Seat> seats = new ArrayList<>();

    public Room(int idRoom, int number) {
        this.idRoom = idRoom;
        this.number = number;
    }

    /** UML: consultarAsientos(): List<Asiento> */
    public List<Seat> getSeats() {
        return seats;
    }

    public void setSeats(List<Seat> seats) {
        this.seats = seats == null ? new ArrayList<>() : seats;
    }

    public int getIdRoom() { return idRoom; }
    public void setIdRoom(int idRoom) { this.idRoom = idRoom; }

    public int getNumber() { return number; }
    public void setNumber(int number) { this.number = number; }

    public Cinema getCinema() { return cinema; }
    public void setCinema(Cinema cinema) { this.cinema = cinema; }

    @Override
    public String toString() {
        return "Sala " + number;
    }
}
