package com.cinemex.repository;

import com.cinemex.model.Movie;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * CRUD de películas de la cartelera local (tabla movies).
 * TMDB es el catálogo; esta tabla es la cartelera del cine.
 */
public class MovieRepository {

    private static final String SELECT_MOVIE =
            "SELECT m.id_movie, m.tmdb_id, m.title, m.synopsis, m.duration, m.rating, m.poster_url, m.release_date, "
          + "GROUP_CONCAT(g.name ORDER BY g.name SEPARATOR ',') AS genre_names "
          + "FROM movies m "
          + "LEFT JOIN movie_genres mg ON mg.id_movie = m.id_movie "
          + "LEFT JOIN genres g ON g.id_genre = mg.id_genre ";

    private static final String GROUP_BY = " GROUP BY m.id_movie ";

    /** READ: todas las películas importadas. */
    public List<Movie> findAll() throws SQLException {
        return query(SELECT_MOVIE + GROUP_BY + "ORDER BY m.title");
    }

    /** READ: películas que tienen funciones de hoy en adelante ("Cartelera Cinemex"). */
    public List<Movie> findWithUpcomingShowtimes() throws SQLException {
        String sql = SELECT_MOVIE
                + "WHERE m.id_movie IN (SELECT id_movie FROM showtimes WHERE show_date >= CURDATE())"
                + GROUP_BY + "ORDER BY m.title";
        return query(sql);
    }

    /** READ: películas locales de un género (filtro por género con el catálogo de la BD). */
    public List<Movie> findByGenre(int idGenre) throws SQLException {
        String sql = SELECT_MOVIE
                + "WHERE m.id_movie IN (SELECT id_movie FROM movie_genres WHERE id_genre = ?)"
                + GROUP_BY + "ORDER BY m.title";
        List<Movie> movies = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idGenre);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    movies.add(map(rs));
                }
            }
        }
        return movies;
    }

    /** READ: busca por id de TMDB (para saber si ya se importó). */
    public Movie findByTmdbId(int tmdbId) throws SQLException {
        String sql = SELECT_MOVIE + "WHERE m.tmdb_id = ?" + GROUP_BY;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, tmdbId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    /**
     * CREATE: importa una película de la API a MySQL junto con sus géneros.
     * El tmdb_id es UNIQUE, así que no se puede guardar dos veces.
     */
    public int insert(Movie movie) throws SQLException {
        if (findByTmdbId(movie.getTmdbId()) != null) {
            throw new SQLException("La película \"" + movie.getTitle() + "\" ya está en la cartelera.");
        }
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int idMovie;
                String sql = "INSERT INTO movies (tmdb_id, title, synopsis, duration, rating, poster_url, release_date) "
                           + "VALUES (?,?,?,?,?,?,?)";
                try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, movie.getTmdbId());
                    ps.setString(2, movie.getTitle());
                    ps.setString(3, movie.getSynopsis());
                    ps.setInt(4, movie.getDuration());
                    ps.setString(5, movie.getRating() == null || movie.getRating().isBlank() ? "NR" : movie.getRating());
                    ps.setString(6, movie.getPosterUrl());
                    ps.setDate(7, toSqlDate(movie.getReleaseDate()));
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        keys.next();
                        idMovie = keys.getInt(1);
                    }
                }
                // Relaciona los géneros por nombre con el catálogo de la tabla genres
                String sqlGenre = "INSERT IGNORE INTO movie_genres (id_movie, id_genre) "
                                + "SELECT ?, id_genre FROM genres WHERE name = ?";
                try (PreparedStatement ps = conn.prepareStatement(sqlGenre)) {
                    for (String genreName : movie.getGenres()) {
                        ps.setInt(1, idMovie);
                        ps.setString(2, genreName);
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }
                conn.commit();
                movie.setIdMovie(idMovie);
                return idMovie;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    /** UPDATE: el admin puede corregir título, clasificación, duración y sinopsis. */
    public void update(Movie movie) throws SQLException {
        String sql = "UPDATE movies SET title = ?, rating = ?, duration = ?, synopsis = ? WHERE id_movie = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, movie.getTitle());
            ps.setString(2, movie.getRating());
            ps.setInt(3, movie.getDuration());
            ps.setString(4, movie.getSynopsis());
            ps.setInt(5, movie.getIdMovie());
            ps.executeUpdate();
        }
    }

    /** DELETE: falla si la película tiene funciones (FK con RESTRICT). */
    public void delete(int idMovie) throws SQLException {
        String sql = "DELETE FROM movies WHERE id_movie = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idMovie);
            ps.executeUpdate();
        }
    }

    private List<Movie> query(String sql) throws SQLException {
        List<Movie> movies = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                movies.add(map(rs));
            }
        }
        return movies;
    }

    private Movie map(ResultSet rs) throws SQLException {
        Movie movie = new Movie();
        movie.setIdMovie(rs.getInt("id_movie"));
        movie.setTmdbId(rs.getInt("tmdb_id"));
        movie.setTitle(rs.getString("title"));
        movie.setSynopsis(rs.getString("synopsis"));
        movie.setDuration(rs.getInt("duration"));
        movie.setRating(rs.getString("rating"));
        movie.setPosterUrl(rs.getString("poster_url"));
        Date release = rs.getDate("release_date");
        movie.setReleaseDate(release == null ? null : release.toString());
        String genres = rs.getString("genre_names");
        if (genres != null && !genres.isBlank()) {
            movie.setGenres(Arrays.asList(genres.split(",")));
        }
        return movie;
    }

    private Date toSqlDate(String text) {
        try {
            return text == null || text.isBlank() ? null : Date.valueOf(text);
        } catch (IllegalArgumentException e) {
            return null;   // fecha con formato inesperado: se guarda vacía
        }
    }
}
