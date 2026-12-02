package com.cinemex.model;

import java.util.ArrayList;
import java.util.List;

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

    public List<Movie> listMovies() {
        return movies;
    }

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
