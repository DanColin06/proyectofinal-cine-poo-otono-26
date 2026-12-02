package com.cinemex.service;

import com.cinemex.api.ApiException;
import com.cinemex.api.CinemexApiClient;
import com.cinemex.api.TmdbClient;
import com.cinemex.model.Billboard;
import com.cinemex.model.Genre;
import com.cinemex.model.Movie;
import com.cinemex.repository.GenreRepository;
import com.cinemex.repository.MovieRepository;
import com.cinemex.util.AppConfig;

import java.sql.SQLException;
import java.util.List;

public class CatalogService {
    public enum Section {
        POPULAR("Populares"),
        NOW_PLAYING("En cartelera"),
        UPCOMING("Próximamente"),
        LOCAL("Funciones en Cinemex");

        private final String label;

        Section(String label) {
            this.label = label;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    @FunctionalInterface
    private interface ApiCall<T> {
        T call() throws ApiException;
    }

    private final CinemexApiClient apiClient = new CinemexApiClient();
    private final TmdbClient tmdbClient = new TmdbClient();
    private final MovieRepository movieRepository = new MovieRepository();
    private final GenreRepository genreRepository = new GenreRepository();

    public Billboard getSection(Section section, int page) throws ApiException, SQLException {
        switch (section) {
            case NOW_PLAYING:
                return fromBestSource(() -> apiClient.getNowPlaying(page), () -> tmdbClient.getNowPlaying(page));
            case UPCOMING:
                return fromBestSource(() -> apiClient.getUpcoming(page), () -> tmdbClient.getUpcoming(page));
            case LOCAL:
                return new Billboard(movieRepository.findWithUpcomingShowtimes(), 1, 1);
            case POPULAR:
            default:
                return fromBestSource(() -> apiClient.getPopular(page), () -> tmdbClient.getPopular(page));
        }
    }

    public Billboard search(String title, int page) throws ApiException {
        return tmdbClient.searchMovies(title, page);
    }

    public Billboard byGenre(Section section, Genre genre, int page) throws ApiException, SQLException {
        if (section == Section.LOCAL) {
            return new Billboard(movieRepository.findByGenre(genre.getIdGenre()), 1, 1);
        }
        return tmdbClient.discoverByGenre(genre.getIdGenre(), page);
    }

    public Movie getDetail(int tmdbId) throws ApiException, SQLException {
        Movie local;
        try {
            local = movieRepository.findByTmdbId(tmdbId);
        } catch (SQLException e) {
            local = null;
        }
        Movie movie;
        try {
            movie = fetchDetail(tmdbId);
        } catch (ApiException e) {
            if (local != null) {
                return local;
            }
            throw e;
        }
        if (local != null) {
            movie.setIdMovie(local.getIdMovie());
            movie.setRating(local.getRating());
        }
        return movie;
    }

    public List<Genre> getGenresFromDatabase() throws SQLException {
        return genreRepository.findAll();
    }

    public int syncGenres() throws ApiException, SQLException {
        List<Genre> genres = tmdbClient.getGenres();
        return genreRepository.saveAll(genres);
    }

    public Movie importMovie(int tmdbId) throws ApiException, SQLException {
        Movie existing = movieRepository.findByTmdbId(tmdbId);
        if (existing != null) {
            throw new SQLException("\"" + existing.getTitle() + "\" ya está en la cartelera.");
        }
        Movie movie = fetchDetail(tmdbId);
        movieRepository.insert(movie);
        return movie;
    }

    private Movie fetchDetail(int tmdbId) throws ApiException {
        return fromBestSource(() -> apiClient.getMovieDetail(tmdbId), () -> tmdbClient.getMovieDetail(tmdbId));
    }

    private <T> T fromBestSource(ApiCall<T> groupApi, ApiCall<T> tmdb) throws ApiException {
        boolean groupApiConfigured = !AppConfig.get("api.url").isEmpty();
        if (!groupApiConfigured) {
            return tmdb.call();
        }
        try {
            return groupApi.call();
        } catch (ApiException e) {
            if (TmdbClient.isConfigured()) {
                System.err.println("API del grupo no disponible (" + e.getMessage() + "). Usando TMDB directo.");
                return tmdb.call();
            }
            throw e;
        }
    }
}
