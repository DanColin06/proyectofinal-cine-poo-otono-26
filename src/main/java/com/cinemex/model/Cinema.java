package com.cinemex.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Cine (UML Entrega 1). Un cine contiene varias salas.
 */
public class Cinema {

    private int idCinema;
    private String name;
    private String address;
    private List<Room> rooms = new ArrayList<>();

    public Cinema(int idCinema, String name, String address) {
        this.idCinema = idCinema;
        this.name = name;
        this.address = address;
    }

    /** UML: consultarSalas(): List<Sala> */
    public List<Room> getRooms() {
        return rooms;
    }

    public void addRoom(Room room) {
        room.setCinema(this);
        rooms.add(room);
    }

    public int getIdCinema() { return idCinema; }
    public void setIdCinema(int idCinema) { this.idCinema = idCinema; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    @Override
    public String toString() {
        return name;
    }
}
