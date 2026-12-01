package com.cinemex.model;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Funcion (UML Entrega 1).
 * RN04: cada función corresponde a una película, una sala y un horario.
 */
public class Showtime {

    private int idShowtime;
    private LocalDate date;
    private LocalTime time;
    private String language;
    private String format;          // 2D, 3D, IMAX, 4DX
    private Movie movie;
    private Room room;

    /** Ids de los asientos que ya tienen boleto confirmado en esta función. */
    private Set<Integer> occupiedSeatIds = new HashSet<>();

    public Showtime() {
    }

    public Showtime(LocalDate date, LocalTime time, String language, String format, Movie movie, Room room) {
        this.date = date;
        this.time = time;
        this.language = language;
        this.format = format;
        this.movie = movie;
        this.room = room;
    }

    /** UML: consultarAsientosDisponibles(): List<Asiento> */
    public List<Seat> getAvailableSeats() {
        List<Seat> available = new ArrayList<>();
        if (room == null) {
            return available;
        }
        for (Seat seat : room.getSeats()) {
            if (!occupiedSeatIds.contains(seat.getIdSeat())) {
                available.add(seat);
            }
        }
        return available;
    }

    /** UML: validarDisponibilidad(asientos): boolean. RN05. */
    public boolean validateAvailability(List<Seat> seats) {
        if (seats == null || seats.isEmpty()) {
            return false;
        }
        for (Seat seat : seats) {
            if (occupiedSeatIds.contains(seat.getIdSeat())) {
                return false;
            }
        }
        return true;
    }

    public boolean isOccupied(Seat seat) {
        return occupiedSeatIds.contains(seat.getIdSeat());
    }

    public int getIdShowtime() { return idShowtime; }
    public void setIdShowtime(int idShowtime) { this.idShowtime = idShowtime; }

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public LocalTime getTime() { return time; }
    public void setTime(LocalTime time) { this.time = time; }

    public String getLanguage() { return language; }
    public void setLanguage(String language) { this.language = language; }

    public String getFormat() { return format; }
    public void setFormat(String format) { this.format = format; }

    public Movie getMovie() { return movie; }
    public void setMovie(Movie movie) { this.movie = movie; }

    public Room getRoom() { return room; }
    public void setRoom(Room room) { this.room = room; }

    public Set<Integer> getOccupiedSeatIds() { return occupiedSeatIds; }
    public void setOccupiedSeatIds(Set<Integer> occupiedSeatIds) {
        this.occupiedSeatIds = occupiedSeatIds == null ? new HashSet<>() : occupiedSeatIds;
    }

    // ----- Getters de apoyo para las columnas de las tablas (TableView) -----

    public String getMovieTitle() {
        return movie == null ? "" : movie.getTitle();
    }

    public String getCinemaName() {
        return room == null || room.getCinema() == null ? "" : room.getCinema().getName();
    }

    public String getRoomName() {
        return room == null ? "" : room.toString();
    }

    @Override
    public String toString() {
        return date + " " + time + " | " + getCinemaName() + " " + getRoomName() + " | " + language + " " + format;
    }
}
