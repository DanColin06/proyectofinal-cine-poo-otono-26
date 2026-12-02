package com.cinemex.api;

import com.cinemex.model.Billboard;
import com.cinemex.model.Movie;
import com.cinemex.util.AppConfig;
import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CinemexApiClient {
    private static final String SERVICE = "la API de películas";
    private final Gson gson = new Gson();

    private static class MoviePageJson {
        int pagina;
        int totalPaginas;
        List<MovieJson> peliculas;
    }

    private static class MovieJson {
        int id;
        String titulo;
        String sinopsis;
        String fechaEstreno;
        int duracion;
        List<String> generos;
        String clasificacion;
        String cartel;
        double calificacion;
    }

    public Billboard getPopular(int page) throws ApiException {
        return getPage("/populares", page);
    }

    public Billboard getNowPlaying(int page) throws ApiException {
        return getPage("/cartelera", page);
    }

    public Billboard getUpcoming(int page) throws ApiException {
        return getPage("/proximos-estrenos", page);
    }

    public Movie getMovieDetail(int tmdbId) throws ApiException {
        String json = HttpHelper.get(baseUrl() + "/" + tmdbId, Collections.emptyMap(), SERVICE);
        try {
            MovieJson movieJson = gson.fromJson(json, MovieJson.class);
            if (movieJson == null || movieJson.id == 0) {
                throw new ApiException("La API no devolvió información de la película.");
            }
            return toMovie(movieJson);
        } catch (JsonSyntaxException e) {
            throw new ApiException("La respuesta de " + SERVICE + " no tiene el formato esperado.", e);
        }
    }

    private Billboard getPage(String path, int page) throws ApiException {
        String json = HttpHelper.get(baseUrl() + path + "?page=" + Math.max(1, page), Collections.emptyMap(), SERVICE);
        try {
            MoviePageJson pageJson = gson.fromJson(json, MoviePageJson.class);
            List<Movie> movies = new ArrayList<>();
            if (pageJson != null && pageJson.peliculas != null) {
                for (MovieJson m : pageJson.peliculas) {
                    movies.add(toMovie(m));
                }
            }
            int current = pageJson == null ? 1 : pageJson.pagina;
            int total = pageJson == null ? 1 : Math.min(pageJson.totalPaginas, 500);
            return new Billboard(movies, current, total);
        } catch (JsonSyntaxException e) {
            throw new ApiException("La respuesta de " + SERVICE + " no tiene el formato esperado.", e);
        }
    }

    private Movie toMovie(MovieJson m) {
        Movie movie = new Movie(m.id, m.titulo, m.sinopsis, m.duracion, m.clasificacion, m.cartel, m.fechaEstreno);
        movie.setVoteAverage(m.calificacion);
        movie.setGenres(m.generos);
        return movie;
    }

    private String baseUrl() throws ApiException {
        String url = AppConfig.get("api.url");
        if (url.isEmpty()) {
            throw new ApiException("Falta api.url en config.properties.");
        }
        return url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
    }
}
