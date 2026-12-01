package com.cinemex.api;

import com.cinemex.model.Billboard;
import com.cinemex.model.Genre;
import com.cinemex.model.Movie;
import com.cinemex.util.AppConfig;
import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Cliente directo de The Movie Database (TMDB). Implementa los seis
 * endpoints que pide la Entrega 2:
 *
 *   GET /3/movie/popular                 -> sección "Populares"
 *   GET /3/movie/now_playing (region=MX) -> sección "En cartelera"
 *   GET /3/movie/upcoming    (region=MX) -> sección "Próximamente"
 *   GET /3/search/movie                  -> barra de búsqueda
 *   GET /3/movie/{movie_id}              -> ficha de la película
 *   GET /3/genre/movie/list              -> catálogo de géneros
 *
 * Además usa /3/discover/movie para el filtro por género.
 * La llave se lee de config.properties (tmdb.token o tmdb.apikey).
 */
public class TmdbClient {

    private static final String BASE_URL = "https://api.themoviedb.org/3";
    private static final String IMAGE_BASE = "https://image.tmdb.org/t/p/w500";
    private static final String SERVICE = "TMDB";

    private final Gson gson = new Gson();

    // ----- Clases con la forma del JSON de TMDB (solo para Gson) -----

    private static class PageJson {
        int page;
        int total_pages;
        List<MovieJson> results;
    }

    private static class MovieJson {
        int id;
        String title;
        String overview;
        String poster_path;
        String release_date;
        double vote_average;
    }

    private static class DetailJson {
        int id;
        String title;
        String overview;
        String poster_path;
        String release_date;
        double vote_average;
        Integer runtime;
        List<GenreJson> genres;
        ReleaseDatesJson release_dates;   // viene con append_to_response=release_dates
    }

    private static class ReleaseDatesJson {
        List<CountryReleaseJson> results;
    }

    private static class CountryReleaseJson {
        String iso_3166_1;
        List<ReleaseJson> release_dates;
    }

    private static class ReleaseJson {
        String certification;
    }

    private static class GenreListJson {
        List<GenreJson> genres;
    }

    private static class GenreJson {
        int id;
        String name;
    }

    /** Indica si hay una llave de TMDB en config.properties. */
    public static boolean isConfigured() {
        return !AppConfig.get("tmdb.token").isEmpty() || !AppConfig.get("tmdb.apikey").isEmpty();
    }

    // ----- Endpoints -----

    public Billboard getPopular(int page) throws ApiException {
        return getPage("/movie/popular?page=" + Math.max(1, page));
    }

    public Billboard getNowPlaying(int page) throws ApiException {
        return getPage("/movie/now_playing?region=MX&page=" + Math.max(1, page));
    }

    public Billboard getUpcoming(int page) throws ApiException {
        return getPage("/movie/upcoming?region=MX&page=" + Math.max(1, page));
    }

    public Billboard searchMovies(String query, int page) throws ApiException {
        if (query == null || query.isBlank()) {
            throw new ApiException("Escribe el título de una película para buscar.");
        }
        String q = URLEncoder.encode(query.trim(), StandardCharsets.UTF_8);
        Billboard result = getPage("/search/movie?query=" + q + "&page=" + Math.max(1, page));
        if (result.listMovies().isEmpty()) {
            throw new ApiException("No se encontraron películas con \"" + query.trim() + "\".");
        }
        return result;
    }

    public Billboard discoverByGenre(int genreId, int page) throws ApiException {
        return getPage("/discover/movie?with_genres=" + genreId + "&sort_by=popularity.desc&region=MX&page=" + Math.max(1, page));
    }

    /** Detalle: sinopsis, duración, géneros, póster y clasificación (MX, o US si no hay). */
    public Movie getMovieDetail(int tmdbId) throws ApiException {
        String json = get("/movie/" + tmdbId + "?append_to_response=release_dates");
        try {
            DetailJson d = gson.fromJson(json, DetailJson.class);
            if (d == null || d.id == 0) {
                throw new ApiException("TMDB no devolvió información de la película.");
            }
            String poster = d.poster_path == null ? null : IMAGE_BASE + d.poster_path;
            Movie movie = new Movie(d.id, d.title, d.overview, d.runtime == null ? 0 : d.runtime,
                    findRating(d.release_dates), poster, d.release_date);
            movie.setVoteAverage(d.vote_average);
            List<String> genres = new ArrayList<>();
            if (d.genres != null) {
                for (GenreJson g : d.genres) {
                    genres.add(g.name);
                }
            }
            movie.setGenres(genres);
            return movie;
        } catch (JsonSyntaxException e) {
            throw new ApiException("La respuesta de TMDB no tiene el formato esperado.", e);
        }
    }

    public List<Genre> getGenres() throws ApiException {
        String json = get("/genre/movie/list");
        try {
            GenreListJson list = gson.fromJson(json, GenreListJson.class);
            List<Genre> genres = new ArrayList<>();
            if (list != null && list.genres != null) {
                for (GenreJson g : list.genres) {
                    genres.add(new Genre(g.id, g.name));
                }
            }
            return genres;
        } catch (JsonSyntaxException e) {
            throw new ApiException("La respuesta de TMDB no tiene el formato esperado.", e);
        }
    }

    // ----- Métodos de apoyo -----

    /** Busca la clasificación de México; si no hay, la de Estados Unidos; si no, "NR". */
    private String findRating(ReleaseDatesJson releaseDates) {
        if (releaseDates == null || releaseDates.results == null) {
            return "NR";
        }
        for (String country : new String[]{"MX", "US"}) {
            for (CountryReleaseJson c : releaseDates.results) {
                if (country.equals(c.iso_3166_1) && c.release_dates != null) {
                    for (ReleaseJson r : c.release_dates) {
                        if (r.certification != null && !r.certification.isBlank()) {
                            return r.certification;
                        }
                    }
                }
            }
        }
        return "NR";
    }

    private Billboard getPage(String pathAndQuery) throws ApiException {
        String json = get(pathAndQuery);
        try {
            PageJson pageJson = gson.fromJson(json, PageJson.class);
            List<Movie> movies = new ArrayList<>();
            if (pageJson != null && pageJson.results != null) {
                for (MovieJson m : pageJson.results) {
                    String poster = m.poster_path == null ? null : IMAGE_BASE + m.poster_path;
                    Movie movie = new Movie(m.id, m.title, m.overview, 0, "NR", poster, m.release_date);
                    movie.setVoteAverage(m.vote_average);
                    movies.add(movie);
                }
            }
            int page = pageJson == null ? 1 : pageJson.page;
            int total = pageJson == null ? 1 : Math.min(pageJson.total_pages, 500); // TMDB permite máximo 500
            return new Billboard(movies, page, total);
        } catch (JsonSyntaxException e) {
            throw new ApiException("La respuesta de TMDB no tiene el formato esperado.", e);
        }
    }

    /** Agrega idioma español y la autenticación (token Bearer o api_key). */
    private String get(String pathAndQuery) throws ApiException {
        String token = AppConfig.get("tmdb.token");
        String apiKey = AppConfig.get("tmdb.apikey");
        if (token.isEmpty() && apiKey.isEmpty()) {
            throw new ApiException("Falta la llave de TMDB (tmdb.token o tmdb.apikey) en config.properties.");
        }
        StringBuilder url = new StringBuilder(BASE_URL).append(pathAndQuery);
        url.append(pathAndQuery.contains("?") ? "&" : "?").append("language=es-MX");

        Map<String, String> headers = new HashMap<>();
        if (!token.isEmpty()) {
            headers.put("Authorization", "Bearer " + token);
        } else {
            url.append("&api_key=").append(apiKey);
        }
        return HttpHelper.get(url.toString(), headers, SERVICE);
    }
}
