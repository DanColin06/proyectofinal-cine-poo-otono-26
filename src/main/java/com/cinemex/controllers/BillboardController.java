package com.cinemex.controllers;

import com.cinemex.model.Billboard;
import com.cinemex.model.Genre;
import com.cinemex.model.Movie;
import com.cinemex.model.User;
import com.cinemex.service.AuthenticationService;
import com.cinemex.service.CatalogService;
import com.cinemex.service.CatalogService.Section;
import com.cinemex.util.Alerts;
import com.cinemex.util.BackgroundTask;
import com.cinemex.util.Navigator;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.animation.ScaleTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

import java.util.concurrent.Callable;

/**
 * Pantalla principal: cartelera (RF01, RF02, RF03).
 * Secciones: Populares, En cartelera, Próximamente (API) y
 * Funciones en Cinemex (películas de MySQL con funciones).
 * Incluye búsqueda por título, filtro por género y paginación.
 */
public class BillboardController {

    /** Qué se está mostrando: una sección, una búsqueda o un género. */
    private enum Mode { SECTION, SEARCH, GENRE }

    @FXML private ComboBox<Section> cbSection;
    @FXML private ComboBox<Genre> cbGenre;
    @FXML private TextField tfSearch;
    @FXML private Button btnPrevious;
    @FXML private Button btnNext;
    @FXML private Button btnAdmin;
    @FXML private Button btnAccount;
    @FXML private Button btnSession;
    @FXML private Label lblPage;
    @FXML private Label lblUser;
    @FXML private Label lblStatus;
    @FXML private FlowPane flowMovies;
    @FXML private ProgressIndicator progress;

    private final CatalogService catalogService = new CatalogService();

    private Mode mode = Mode.SECTION;
    private int currentPage = 1;
    private Billboard currentBillboard;

    /** Se ejecuta automáticamente después de cargar el FXML. */
    @FXML
    private void initialize() {
        User user = AuthenticationService.getCurrentUser();
        if (user == null) {
            lblUser.setText("¡Hola! Estás como visitante");
            btnSession.setText("Iniciar sesión");
            btnAccount.setVisible(false);
            btnAccount.setManaged(false);
        } else {
            lblUser.setText("¡Hola, " + user.getFirstNames() + "!" + (user.isAdmin() ? "  · Admin" : ""));
            btnSession.setText("Cerrar sesión");
        }
        boolean admin = AuthenticationService.isAdmin();
        btnAdmin.setVisible(admin);
        btnAdmin.setManaged(admin);

        cbSection.setItems(FXCollections.observableArrayList(Section.values()));
        cbSection.getSelectionModel().select(Section.POPULAR);
        cbSection.setOnAction(event -> {
            mode = Mode.SECTION;
            cbGenre.getSelectionModel().clearSelection();
            tfSearch.clear();
            currentPage = 1;
            loadMovies();
        });

        loadGenres();
        loadMovies();
    }

    /** Carga el catálogo de géneros desde MySQL para el filtro. */
    private void loadGenres() {
        BackgroundTask.run(
                catalogService::getGenresFromDatabase,
                genres -> cbGenre.setItems(FXCollections.observableArrayList(genres)),
                error -> lblStatus.setText("No se cargaron los géneros: " + BackgroundTask.friendlyMessage(error)));
    }

    @FXML
    private void handleSearch() {
        if (tfSearch.getText().isBlank()) {
            Alerts.warning("Búsqueda", "Escribe el título de una película.");
            return;
        }
        mode = Mode.SEARCH;
        currentPage = 1;
        loadMovies();
    }

    @FXML
    private void handleGenreFilter() {
        if (cbGenre.getValue() == null) {
            return;
        }
        mode = Mode.GENRE;
        currentPage = 1;
        loadMovies();
    }

    @FXML
    private void handleClearFilters() {
        tfSearch.clear();
        cbGenre.getSelectionModel().clearSelection();
        mode = Mode.SECTION;
        currentPage = 1;
        loadMovies();
    }

    @FXML
    private void handlePrevious() {
        if (currentBillboard != null && currentBillboard.hasPreviousPage()) {
            currentPage--;
            loadMovies();
        }
    }

    @FXML
    private void handleNext() {
        if (currentBillboard != null && currentBillboard.hasNextPage()) {
            currentPage++;
            loadMovies();
        }
    }

    /** Pide las películas en segundo plano según el modo actual. */
    private void loadMovies() {
        Section section = cbSection.getValue();
        String searchText = tfSearch.getText();
        Genre genre = cbGenre.getValue();
        int page = currentPage;

        Callable<Billboard> work;
        switch (mode) {
            case SEARCH:
                work = () -> catalogService.search(searchText, page);
                break;
            case GENRE:
                work = () -> catalogService.byGenre(section, genre, page);
                break;
            default:
                work = () -> catalogService.getSection(section, page);
        }

        setLoading(true);
        BackgroundTask.run(work,
                billboard -> {
                    setLoading(false);
                    currentBillboard = billboard;
                    showMovies(billboard);
                },
                error -> {
                    setLoading(false);
                    flowMovies.getChildren().clear();
                    lblStatus.setText(BackgroundTask.friendlyMessage(error));
                    Alerts.error("No se pudieron cargar las películas", BackgroundTask.friendlyMessage(error));
                });
    }

    private void showMovies(Billboard billboard) {
        flowMovies.getChildren().clear();
        for (Movie movie : billboard.listMovies()) {
            flowMovies.getChildren().add(createMovieCard(movie));
        }
        lblPage.setText("Página " + billboard.getPage() + " de " + billboard.getTotalPages());
        btnPrevious.setDisable(!billboard.hasPreviousPage());
        btnNext.setDisable(!billboard.hasNextPage());
        if (billboard.listMovies().isEmpty()) {
            boolean local = cbSection.getValue() == Section.LOCAL;
            flowMovies.getChildren().add(createEmptyState(
                    local ? "Todavía no hay funciones programadas" : "No encontramos películas",
                    local ? "Cuando el administrador importe películas y les cree funciones, aparecerán aquí."
                          : "Prueba con otra sección, otro género u otro título."));
            lblStatus.setText("Sin resultados");
        } else {
            lblStatus.setText(billboard.listMovies().size() + " películas · haz clic en una para ver su información");
        }
    }

    /** Mensaje amable cuando no hay nada que mostrar. */
    private VBox createEmptyState(String title, String message) {
        Label lblTitle = new Label(title);
        lblTitle.getStyleClass().add("empty-title");
        Label lblMessage = new Label(message);
        lblMessage.getStyleClass().add("muted");
        lblMessage.setWrapText(true);
        VBox box = new VBox(8, lblTitle, lblMessage);
        box.setAlignment(Pos.CENTER);
        box.getStyleClass().add("empty-state");
        box.setPrefWidth(Math.max(600, flowMovies.getWidth() - 40));
        return box;
    }

    /** Tarjeta con póster, calificación y título. Al hacer clic abre el detalle. */
    private VBox createMovieCard(Movie movie) {
        StackPane posterBox = new StackPane();
        posterBox.getStyleClass().add("poster-box");
        posterBox.setPrefSize(170, 255);
        posterBox.setMaxSize(170, 255);
        if (movie.getPosterUrl() != null && !movie.getPosterUrl().isBlank()) {
            // El último "true" carga la imagen en segundo plano
            ImageView poster = new ImageView(new Image(movie.getPosterUrl(), 170, 255, false, true, true));
            poster.setFitWidth(170);
            poster.setFitHeight(255);
            // Esquinas redondeadas arriba
            Rectangle clip = new Rectangle(170, 255);
            clip.setArcWidth(28);
            clip.setArcHeight(28);
            poster.setClip(clip);
            posterBox.getChildren().add(poster);
        } else {
            Label noPoster = new Label("Sin póster");
            noPoster.getStyleClass().add("muted");
            posterBox.getChildren().add(noPoster);
        }

        // Calificación de TMDB en la esquina
        if (movie.getVoteAverage() > 0) {
            Label rating = new Label(String.format("★ %.1f", movie.getVoteAverage()));
            rating.getStyleClass().add("rating-badge");
            StackPane.setAlignment(rating, Pos.TOP_RIGHT);
            StackPane.setMargin(rating, new Insets(8));
            posterBox.getChildren().add(rating);
        }
        // Etiqueta si ya está en la cartelera de Cinemex
        if (movie.isImported()) {
            Label local = new Label("En Cinemex");
            local.getStyleClass().add("local-badge");
            StackPane.setAlignment(local, Pos.BOTTOM_LEFT);
            StackPane.setMargin(local, new Insets(8));
            posterBox.getChildren().add(local);
        }

        Label title = new Label(movie.getTitle());
        title.setWrapText(true);
        title.setMaxWidth(170);
        title.getStyleClass().add("movie-title");

        String date = movie.getReleaseDate() == null || movie.getReleaseDate().isBlank()
                ? "Fecha por confirmar" : "Estreno: " + movie.getReleaseDate();
        Label info = new Label(movie.isImported() ? "Clasificación " + movie.getRating() : date);
        info.getStyleClass().add("movie-info");

        VBox card = new VBox(8, posterBox, title, info);
        card.setAlignment(Pos.TOP_LEFT);
        card.setPrefWidth(170);
        card.setMaxWidth(170);
        card.getStyleClass().add("movie-card");
        card.setOnMouseClicked(event -> openDetail(movie));
        // Pequeña animación al pasar el mouse
        card.setOnMouseEntered(event -> animate(card, 1.04));
        card.setOnMouseExited(event -> animate(card, 1.0));
        Tooltip.install(card, new Tooltip("Ver información de " + movie.getTitle()));
        return card;
    }

    private void animate(VBox card, double scale) {
        ScaleTransition transition = new ScaleTransition(Duration.millis(140), card);
        transition.setToX(scale);
        transition.setToY(scale);
        transition.play();
    }

    private void openDetail(Movie movie) {
        MovieDetailController controller = Navigator.goTo("movie-detail.fxml", "Cinemex - " + movie.getTitle());
        if (controller != null) {
            controller.setMovie(movie.getTmdbId());
        }
    }

    private void setLoading(boolean loading) {
        progress.setVisible(loading);
        if (loading) {
            lblStatus.setText("Cargando películas...");
            btnPrevious.setDisable(true);
            btnNext.setDisable(true);
        }
    }

    @FXML
    private void handleAccount() {
        Navigator.goTo("account.fxml", "Cinemex Loop - Mi cuenta");
    }

    @FXML
    private void handleAdmin() {
        Navigator.goTo("admin.fxml", "Cinemex - Administración");
    }

    @FXML
    private void handleAbout() {
        Navigator.goTo("about.fxml", "Cinemex - Acerca de");
    }

    /** Iniciar sesión (visitante) o cerrar sesión (RN10). */
    @FXML
    private void handleSession() {
        new AuthenticationService().logout();
        Navigator.goTo("login.fxml", "Cinemex - Iniciar sesión");
    }
}
