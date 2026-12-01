package com.cinemex.repository;

import com.cinemex.model.Genre;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Catálogo de géneros en la base de datos (tabla genres).
 */
public class GenreRepository {

    public List<Genre> findAll() throws SQLException {
        List<Genre> genres = new ArrayList<>();
        String sql = "SELECT id_genre, name FROM genres ORDER BY name";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                genres.add(new Genre(rs.getInt("id_genre"), rs.getString("name")));
            }
        }
        return genres;
    }

    /** Inserta o actualiza los géneros que vienen de la API (/genre/movie/list). */
    public int saveAll(List<Genre> genres) throws SQLException {
        String sql = "INSERT INTO genres (id_genre, name) VALUES (?, ?) "
                   + "ON DUPLICATE KEY UPDATE name = VALUES(name)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Genre genre : genres) {
                ps.setInt(1, genre.getIdGenre());
                ps.setString(2, genre.getName());
                ps.addBatch();
            }
            ps.executeBatch();
            return genres.size();
        }
    }
}
