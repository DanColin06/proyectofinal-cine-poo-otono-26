package com.cinemex.repository;

import com.cinemex.model.Cinema;
import com.cinemex.model.Room;
import com.cinemex.model.Seat;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Lectura de cines, salas y asientos (tablas cinemas, rooms y seats).
 * Estos datos vienen de data.sql (el alcance excluye un panel para crear cines).
 */
public class CinemaRepository {

    /** Devuelve los cines con sus salas (sin asientos, para que sea rápido). */
    public List<Cinema> findAllWithRooms() throws SQLException {
        String sql = "SELECT c.id_cinema, c.name, c.address, r.id_room, r.number "
                   + "FROM cinemas c LEFT JOIN rooms r ON r.id_cinema = c.id_cinema "
                   + "ORDER BY c.name, r.number";
        Map<Integer, Cinema> cinemas = new LinkedHashMap<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int idCinema = rs.getInt("id_cinema");
                Cinema cinema = cinemas.get(idCinema);
                if (cinema == null) {
                    cinema = new Cinema(idCinema, rs.getString("name"), rs.getString("address"));
                    cinemas.put(idCinema, cinema);
                }
                int idRoom = rs.getInt("id_room");
                if (!rs.wasNull()) {
                    cinema.addRoom(new Room(idRoom, rs.getInt("number")));
                }
            }
        }
        return new ArrayList<>(cinemas.values());
    }

    /** Asientos de una sala, ordenados por fila y número. */
    public List<Seat> findSeatsByRoom(int idRoom) throws SQLException {
        List<Seat> seats = new ArrayList<>();
        String sql = "SELECT id_seat, seat_row, number, type FROM seats WHERE id_room = ? ORDER BY seat_row, number";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idRoom);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    seats.add(new Seat(rs.getInt("id_seat"), rs.getString("seat_row"),
                            rs.getInt("number"), rs.getString("type")));
                }
            }
        }
        return seats;
    }
}
