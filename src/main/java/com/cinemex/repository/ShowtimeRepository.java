package com.cinemex.repository;

import com.cinemex.model.Cinema;
import com.cinemex.model.Movie;
import com.cinemex.model.Room;
import com.cinemex.model.Showtime;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Time;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * CRUD de funciones (tabla showtimes).
 */
public class ShowtimeRepository {

    private static final String SELECT_SHOWTIME =
            "SELECT s.id_showtime, s.show_date, s.show_time, s.language, s.format, "
          + "m.id_movie, m.tmdb_id, m.title, m.duration, m.rating, m.poster_url, "
          + "r.id_room, r.number, c.id_cinema, c.name AS cinema_name, c.address "
          + "FROM showtimes s "
          + "JOIN movies m ON m.id_movie = s.id_movie "
          + "JOIN rooms r ON r.id_room = s.id_room "
          + "JOIN cinemas c ON c.id_cinema = r.id_cinema ";

    /** READ: todas las funciones (pantalla del admin). */
    public List<Showtime> findAll() throws SQLException {
        String sql = SELECT_SHOWTIME + "ORDER BY s.show_date DESC, s.show_time";
        List<Showtime> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(map(rs));
            }
        }
        return list;
    }

    /** READ (RF06): funciones de una película de hoy en adelante. */
    public List<Showtime> findUpcomingByMovie(int idMovie) throws SQLException {
        String sql = SELECT_SHOWTIME
                + "WHERE s.id_movie = ? AND s.show_date >= CURDATE() "
                + "ORDER BY s.show_date, c.name, s.show_time";
        List<Showtime> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idMovie);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(map(rs));
                }
            }
        }
        return list;
    }

    /** Ids de asientos con boleto en una función (para saber cuáles están ocupados). */
    public Set<Integer> findOccupiedSeatIds(int idShowtime) throws SQLException {
        Set<Integer> ids = new HashSet<>();
        String sql = "SELECT id_seat FROM tickets WHERE id_showtime = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idShowtime);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ids.add(rs.getInt("id_seat"));
                }
            }
        }
        return ids;
    }

    /** CREATE */
    public int insert(Showtime showtime) throws SQLException {
        String sql = "INSERT INTO showtimes (id_movie, id_room, show_date, show_time, language, format) VALUES (?,?,?,?,?,?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            fill(ps, showtime);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                showtime.setIdShowtime(keys.getInt(1));
            }
            return showtime.getIdShowtime();
        }
    }

    /** UPDATE */
    public void update(Showtime showtime) throws SQLException {
        String sql = "UPDATE showtimes SET id_movie = ?, id_room = ?, show_date = ?, show_time = ?, language = ?, format = ? "
                   + "WHERE id_showtime = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            fill(ps, showtime);
            ps.setInt(7, showtime.getIdShowtime());
            ps.executeUpdate();
        }
    }

    /** DELETE: falla si ya hay boletos vendidos (FK con RESTRICT). */
    public void delete(int idShowtime) throws SQLException {
        String sql = "DELETE FROM showtimes WHERE id_showtime = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idShowtime);
            ps.executeUpdate();
        }
    }

    private void fill(PreparedStatement ps, Showtime s) throws SQLException {
        ps.setInt(1, s.getMovie().getIdMovie());
        ps.setInt(2, s.getRoom().getIdRoom());
        ps.setDate(3, Date.valueOf(s.getDate()));
        ps.setTime(4, Time.valueOf(s.getTime()));
        ps.setString(5, s.getLanguage());
        ps.setString(6, s.getFormat());
    }

    private Showtime map(ResultSet rs) throws SQLException {
        Movie movie = new Movie();
        movie.setIdMovie(rs.getInt("id_movie"));
        movie.setTmdbId(rs.getInt("tmdb_id"));
        movie.setTitle(rs.getString("title"));
        movie.setDuration(rs.getInt("duration"));
        movie.setRating(rs.getString("rating"));
        movie.setPosterUrl(rs.getString("poster_url"));

        Cinema cinema = new Cinema(rs.getInt("id_cinema"), rs.getString("cinema_name"), rs.getString("address"));
        Room room = new Room(rs.getInt("id_room"), rs.getInt("number"));
        cinema.addRoom(room);

        Showtime showtime = new Showtime(rs.getDate("show_date").toLocalDate(), rs.getTime("show_time").toLocalTime(),
                rs.getString("language"), rs.getString("format"), movie, room);
        showtime.setIdShowtime(rs.getInt("id_showtime"));
        return showtime;
    }
}
