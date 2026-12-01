package com.cinemex.controllers;

import com.cinemex.model.Movie;
import com.cinemex.service.AuthenticationService;
import com.cinemex.service.CatalogService;
import com.cinemex.util.Alerts;
import com.cinemex.util.BackgroundTask;
import com.cinemex.util.Navigator;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.shape.Rectangle;

/**
 * Ficha de la película (RF03): sinopsis, duración, géneros, póster y clasificación.
 * Usa el endpoint de detalle de la API (/3/movie/{movie_id}).
 */
public class MovieDetailController {

    @FXML private ImageView ivPoster;
    @FXML private Label lblTitle;
    @FXML private Label lblRating;
    @FXML private Label lblDuration;
    @FXML private Label lblGenres;
    @FXML private Label lblReleaseDate;
    @FXML private Label lblVotes;
    @FXML private Label lblSynopsis;
    @FXML private Label lblStatus;
    @FXML private Button btnBuy;
    @FXML private Button btnImport;
    @FXML private ProgressIndicator progress;

    private final CatalogService catalogService = new CatalogService();
    private Movie movie;

    @FXML
    private void initialize() {
        Rectangle clip = new Rectangle(300, 450);
        clip.setArcWidth(30);
        clip.setArcHeight(30);
        ivPoster.setClip(clip);
        btnBuy.setDisable(true);
        btnImport.setVisible(false);
        btnImport.setManaged(false);
    }

    /** La cartelera llama a este método para indicar qué película mostrar. */
    public void setMovie(int tmdbId) {
        progress.setVisible(true);
        lblStatus.setText("Cargando información...");
        BackgroundTask.run(
                () -> catalogService.getDetail(tmdbId),
                loaded -> {
                    progress.setVisible(false);
                    movie = loaded;
                    showMovie();
                },
                error -> {
                    progress.setVisible(false);
                    lblStatus.setText(BackgroundTask.friendlyMessage(error));
                    Alerts.error("No se pudo cargar la película", BackgroundTask.friendlyMessage(error));
                });
    }

    private void showMovie() {
        lblTitle.setText(movie.getTitle());
        lblRating.setText("Clasificación: " + movie.getRating());
        lblDuration.setText(movie.getDuration() > 0 ? "Duración: " + movie.getDuration() + " min" : "Duración: por confirmar");
        lblGenres.setText("Géneros: " + (movie.getGenres().isEmpty() ? "—" : String.join(", ", movie.getGenres())));
        lblReleaseDate.setText("Estreno: " + (movie.getReleaseDate() == null ? "por confirmar" : movie.getReleaseDate()));
        lblVotes.setText(String.format("Calificación TMDB: %.1f / 10", movie.getVoteAverage()));
        lblSynopsis.setText(movie.getSynopsis() == null || movie.getSynopsis().isBlank()
                ? "Sinopsis no disponible." : movie.getSynopsis());
        if (movie.getPosterUrl() != null) {
            ivPoster.setImage(new Image(movie.getPosterUrl(), 300, 450, false, true, true));
        }

        if (movie.isImported()) {
            btnBuy.setDisable(false);
            lblStatus.setText("Esta película está en la cartelera de Cinemex.");
        } else {
            btnBuy.setDisable(true);
            lblStatus.setText(AuthenticationService.isAdmin()
                    ? "Todavía no está en la cartelera. Impórtala para poder programarle funciones."
                    : "Esta película todavía no tiene funciones en Cinemex. ¡Vuelve pronto!");
        }
        boolean canImport = AuthenticationService.isAdmin() && !movie.isImported();
        btnImport.setVisible(canImport);
        btnImport.setManaged(canImport);
    }

    /** RN03: para comprar se necesita sesión. */
    @FXML
    private void handleBuy() {
        if (AuthenticationService.getCurrentUser() == null) {
            if (Alerts.confirm("Inicia sesión", "Para comprar boletos necesitas iniciar sesión. ¿Ir a iniciar sesión?")) {
                Navigator.goTo("login.fxml", "Cinemex - Iniciar sesión");
            }
            return;
        }
        PurchaseController controller = Navigator.goTo("purchase.fxml", "Cinemex - Comprar boletos");
        if (controller != null) {
            controller.setMovie(movie);
        }
    }

    /** Admin: importa la película de la API a MySQL (guarda su tmdb_id). */
    @FXML
    private void handleImport() {
        btnImport.setDisable(true);
        BackgroundTask.run(
                () -> catalogService.importMovie(movie.getTmdbId()),
                imported -> {
                    movie.setIdMovie(imported.getIdMovie());
                    btnImport.setDisable(false);
                    showMovie();
                    Alerts.info("Película importada", "\"" + movie.getTitle()
                            + "\" se agregó a la cartelera. Ahora prográmale funciones en Administración.");
                },
                error -> {
                    btnImport.setDisable(false);
                    Alerts.error("No se pudo importar", BackgroundTask.friendlyMessage(error));
                });
    }

    @FXML
    private void handleBack() {
        Navigator.goTo("billboard.fxml", "Cinemex - Cartelera");
    }
}
