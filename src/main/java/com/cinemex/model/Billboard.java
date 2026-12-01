package com.cinemex.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Cartelera (UML Entrega 1).
 * Organiza la consulta del catálogo: guarda una lista de películas.
 * Como la API devuelve los resultados por páginas, también guarda
 * la página actual y el total de páginas.
 */
public class Billboard {

    private List<Movie> movies = new ArrayList<>();
    private int page = 1;
    private int totalPages = 1;

    public Billboard() {
    }

    public Billboard(List<Movie> movies, int page, int totalPages) {
        this.movies = movies == null ? new ArrayList<>() : movies;
        this.page = Math.max(1, page);
        this.totalPages = Math.max(1, totalPages);
    }

    /** UML: listarPeliculas(): List<Pelicula> */
    public List<Movie> listMovies() {
        return movies;
    }

    /** UML: buscarPelicula(titulo): Pelicula. Devuelve la primera coincidencia o null. */
    public Movie searchMovie(String title) {
        if (title == null || title.isBlank()) {
            return null;
        }
        String text = title.trim().toLowerCase();
        for (Movie movie : movies) {
            if (movie.getTitle() != null && movie.getTitle().toLowerCase().contains(text)) {
                return movie;
            }
        }
        return null;
    }

    public boolean hasNextPage() {
        return page < totalPages;
    }

    public boolean hasPreviousPage() {
        return page > 1;
    }

    public int getPage() { return page; }
    public int getTotalPages() { return totalPages; }
}
