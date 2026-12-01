package com.cinemex.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Pelicula (UML Entrega 1).
 * Atributos del diseño: idMovie, title, synopsis, duration, rating.
 * Agregados en la Entrega 2 (ver README): tmdbId, posterUrl, releaseDate,
 * voteAverage y genres, porque el catálogo ahora viene de la API.
 */
public class Movie {

    private int idMovie;          // id en MySQL (0 si todavía no se importa)
    private int tmdbId;           // id de TMDB (único en la base de datos)
    private String title;
    private String synopsis;
    private int duration;         // minutos
    private String rating;        // clasificación: A, B, B15, C, NR...
    private String posterUrl;
    private String releaseDate;   // formato yyyy-MM-dd
    private double voteAverage;
    private List<String> genres = new ArrayList<>();

    public Movie() {
    }

    public Movie(int tmdbId, String title, String synopsis, int duration, String rating,
                 String posterUrl, String releaseDate) {
        this.tmdbId = tmdbId;
        this.title = title;
        this.synopsis = synopsis;
        this.duration = duration;
        this.rating = rating;
        this.posterUrl = posterUrl;
        this.releaseDate = releaseDate;
    }

    /** UML: consultarInformacion(): String */
    public String getInformation() {
        String durationText = duration > 0 ? duration + " min" : "Duración no disponible";
        String genresText = genres.isEmpty() ? "Sin géneros" : String.join(", ", genres);
        return title + "\n"
                + "Clasificación: " + (rating == null ? "NR" : rating) + " | " + durationText + "\n"
                + "Géneros: " + genresText + "\n"
                + "Estreno: " + (releaseDate == null || releaseDate.isBlank() ? "Por confirmar" : releaseDate) + "\n\n"
                + (synopsis == null || synopsis.isBlank() ? "Sinopsis no disponible." : synopsis);
    }

    /** Indica si la película ya está guardada en la cartelera local (MySQL). */
    public boolean isImported() {
        return idMovie > 0;
    }

    public int getIdMovie() { return idMovie; }
    public void setIdMovie(int idMovie) { this.idMovie = idMovie; }

    public int getTmdbId() { return tmdbId; }
    public void setTmdbId(int tmdbId) { this.tmdbId = tmdbId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getSynopsis() { return synopsis; }
    public void setSynopsis(String synopsis) { this.synopsis = synopsis; }

    public int getDuration() { return duration; }
    public void setDuration(int duration) { this.duration = duration; }

    public String getRating() { return rating; }
    public void setRating(String rating) { this.rating = rating; }

    public String getPosterUrl() { return posterUrl; }
    public void setPosterUrl(String posterUrl) { this.posterUrl = posterUrl; }

    public String getReleaseDate() { return releaseDate; }
    public void setReleaseDate(String releaseDate) { this.releaseDate = releaseDate; }

    public double getVoteAverage() { return voteAverage; }
    public void setVoteAverage(double voteAverage) { this.voteAverage = voteAverage; }

    public List<String> getGenres() { return genres; }
    public void setGenres(List<String> genres) {
        this.genres = genres == null ? new ArrayList<>() : new ArrayList<>(genres);
    }

    /** Texto que se muestra en los ComboBox. */
    @Override
    public String toString() {
        return title;
    }
}
