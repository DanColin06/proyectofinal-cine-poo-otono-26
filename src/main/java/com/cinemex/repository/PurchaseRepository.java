package com.cinemex.repository;

import com.cinemex.model.Cinema;
import com.cinemex.model.Movie;
import com.cinemex.model.Payment;
import com.cinemex.model.Purchase;
import com.cinemex.model.Room;
import com.cinemex.model.Seat;
import com.cinemex.model.Showtime;
import com.cinemex.model.Ticket;
import com.cinemex.model.User;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Guarda y consulta compras con sus boletos y su pago
 * (tablas purchases, tickets y payments). RN09.
 */
public class PurchaseRepository {

    /**
     * CREATE: guarda la compra, sus boletos y el pago en UNA transacción.
     * Si otro usuario compró uno de los asientos un segundo antes, la llave
     * única (id_showtime, id_seat) lo impide y se hace rollback (RN05).
     */
    public int save(Purchase purchase) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int idPurchase;
                String sqlPurchase = "INSERT INTO purchases (id_user, id_showtime, purchase_date, total, status) VALUES (?,?,?,?,?)";
                try (PreparedStatement ps = conn.prepareStatement(sqlPurchase, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, purchase.getUser().getIdUser());
                    ps.setInt(2, purchase.getShowtime().getIdShowtime());
                    ps.setDate(3, Date.valueOf(purchase.getDate()));
                    ps.setDouble(4, purchase.getTotal());
                    ps.setString(5, purchase.getStatus());
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        keys.next();
                        idPurchase = keys.getInt(1);
                    }
                }

                String sqlTicket = "INSERT INTO tickets (id_purchase, id_showtime, id_seat, type, price) VALUES (?,?,?,?,?)";
                try (PreparedStatement ps = conn.prepareStatement(sqlTicket)) {
                    for (Ticket ticket : purchase.getTickets()) {
                        ps.setInt(1, idPurchase);
                        ps.setInt(2, purchase.getShowtime().getIdShowtime());
                        ps.setInt(3, ticket.getSeat().getIdSeat());
                        ps.setString(4, ticket.getType());
                        ps.setDouble(5, ticket.getPrice());
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }

                Payment payment = purchase.getPayment();
                String sqlPayment = "INSERT INTO payments (id_purchase, method, amount, status) VALUES (?,?,?,?)";
                try (PreparedStatement ps = conn.prepareStatement(sqlPayment)) {
                    ps.setInt(1, idPurchase);
                    ps.setString(2, payment.getMethod());
                    ps.setDouble(3, payment.getAmount());
                    ps.setString(4, payment.getStatus());
                    ps.executeUpdate();
                }

                conn.commit();
                purchase.setIdPurchase(idPurchase);
                return idPurchase;
            } catch (SQLException e) {
                conn.rollback();
                // SQLState 23000 = violación de una restricción (la llave única de asiento por función)
                if (e instanceof SQLIntegrityConstraintViolationException
                        || e.getCause() instanceof SQLIntegrityConstraintViolationException
                        || "23000".equals(e.getSQLState())) {
                    throw new SQLException("Uno de los asientos se acaba de vender. Elige otros asientos.", e);
                }
                throw e;
            }
        }
    }

    /** READ: historial de compras de un usuario (o de todos si user es null). */
    public List<Purchase> findByUser(User user) throws SQLException {
        String sql = "SELECT p.id_purchase, p.purchase_date, p.total, p.status, "
                   + "s.id_showtime, s.show_date, s.show_time, s.language, s.format, "
                   + "m.id_movie, m.title, r.id_room, r.number AS room_number, c.id_cinema, c.name AS cinema_name, c.address, "
                   + "t.id_ticket, t.type, t.price, se.id_seat, se.seat_row, se.number AS seat_number, se.type AS seat_type, "
                   + "pay.method, pay.amount, pay.status AS pay_status "
                   + "FROM purchases p "
                   + "JOIN showtimes s ON s.id_showtime = p.id_showtime "
                   + "JOIN movies m ON m.id_movie = s.id_movie "
                   + "JOIN rooms r ON r.id_room = s.id_room "
                   + "JOIN cinemas c ON c.id_cinema = r.id_cinema "
                   + "LEFT JOIN tickets t ON t.id_purchase = p.id_purchase "
                   + "LEFT JOIN seats se ON se.id_seat = t.id_seat "
                   + "LEFT JOIN payments pay ON pay.id_purchase = p.id_purchase "
                   + (user != null ? "WHERE p.id_user = ? " : "")
                   + "ORDER BY p.id_purchase DESC, se.seat_row, se.number";

        Map<Integer, Purchase> purchases = new LinkedHashMap<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (user != null) {
                ps.setInt(1, user.getIdUser());
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int idPurchase = rs.getInt("id_purchase");
                    Purchase purchase = purchases.get(idPurchase);
                    if (purchase == null) {
                        purchase = mapPurchase(rs, user);
                        purchases.put(idPurchase, purchase);
                    }
                    int idTicket = rs.getInt("id_ticket");
                    if (!rs.wasNull()) {
                        Seat seat = new Seat(rs.getInt("id_seat"), rs.getString("seat_row"),
                                rs.getInt("seat_number"), rs.getString("seat_type"));
                        Ticket ticket = Ticket.create(rs.getString("type"), seat);
                        ticket.setIdTicket(idTicket);
                        ticket.setPrice(rs.getDouble("price"));
                        purchase.getTickets().add(ticket);
                    }
                }
            }
        }
        return new ArrayList<>(purchases.values());
    }

    /** DELETE: cancela una compra; sus boletos y pago se borran en cascada y los asientos se liberan. */
    public void delete(int idPurchase) throws SQLException {
        String sql = "DELETE FROM purchases WHERE id_purchase = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPurchase);
            ps.executeUpdate();
        }
    }

    private Purchase mapPurchase(ResultSet rs, User user) throws SQLException {
        Movie movie = new Movie();
        movie.setIdMovie(rs.getInt("id_movie"));
        movie.setTitle(rs.getString("title"));

        Cinema cinema = new Cinema(rs.getInt("id_cinema"), rs.getString("cinema_name"), rs.getString("address"));
        Room room = new Room(rs.getInt("id_room"), rs.getInt("room_number"));
        cinema.addRoom(room);

        Showtime showtime = new Showtime(rs.getDate("show_date").toLocalDate(), rs.getTime("show_time").toLocalTime(),
                rs.getString("language"), rs.getString("format"), movie, room);
        showtime.setIdShowtime(rs.getInt("id_showtime"));

        Purchase purchase = new Purchase(user, showtime);
        purchase.setIdPurchase(rs.getInt("id_purchase"));
        purchase.setDate(rs.getDate("purchase_date").toLocalDate());
        purchase.setTotal(rs.getDouble("total"));
        purchase.setStatus(rs.getString("status"));

        String method = rs.getString("method");
        if (method != null) {
            Payment payment = new Payment();
            payment.setMethod(method);
            payment.setAmount(rs.getDouble("amount"));
            payment.setStatus(rs.getString("pay_status"));
            purchase.setPayment(payment);
        }
        return purchase;
    }
}
