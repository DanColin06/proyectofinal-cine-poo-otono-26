package com.cinemex.controllers;

import com.cinemex.model.Cinema;
import com.cinemex.model.Movie;
import com.cinemex.model.Role;
import com.cinemex.model.Room;
import com.cinemex.model.Showtime;
import com.cinemex.model.User;
import com.cinemex.repository.CinemaRepository;
import com.cinemex.repository.MovieRepository;
import com.cinemex.repository.ShowtimeRepository;
import com.cinemex.repository.UserRepository;
import com.cinemex.service.AuthenticationService;
import com.cinemex.service.CatalogService;
import com.cinemex.util.Alerts;
import com.cinemex.util.BackgroundTask;
import com.cinemex.util.Navigator;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;

/**
 * Panel del administrador con tres pestañas:
 *  - Películas: importar desde la API, sincronizar géneros, editar y eliminar (CRUD).
 *  - Funciones: crear, consultar, actualizar y eliminar funciones (CRUD).
 *  - Usuarios: consultar, cambiar rol, activar/desactivar y eliminar (CRUD).
 * Cada botón tiene su propio método (no se compara el texto del botón).
 */
public class AdminController {

    // ---------- Películas ----------
    @FXML private TableView<Movie> tvMovies;
    @FXML private TableColumn<Movie, Integer> colMovieId;
    @FXML private TableColumn<Movie, Integer> colMovieTmdb;
    @FXML private TableColumn<Movie, String> colMovieTitle;
    @FXML private TableColumn<Movie, String> colMovieRating;
    @FXML private TableColumn<Movie, Integer> colMovieDuration;
    @FXML private TextField tfImportTmdbId;
    @FXML private TextField tfMovieTitle;
    @FXML private TextField tfMovieRating;
    @FXML private TextField tfMovieDuration;
    @FXML private TextArea taMovieSynopsis;

    // ---------- Funciones ----------
    @FXML private TableView<Showtime> tvShowtimes;
    @FXML private TableColumn<Showtime, Integer> colShowId;
    @FXML private TableColumn<Showtime, String> colShowMovie;
    @FXML private TableColumn<Showtime, String> colShowCinema;
    @FXML private TableColumn<Showtime, String> colShowRoom;
    @FXML private TableColumn<Showtime, LocalDate> colShowDate;
    @FXML private TableColumn<Showtime, LocalTime> colShowTime;
    @FXML private TableColumn<Showtime, String> colShowLanguage;
    @FXML private TableColumn<Showtime, String> colShowFormat;
    @FXML private ComboBox<Movie> cbShowMovie;
    @FXML private ComboBox<Cinema> cbShowCinema;
    @FXML private ComboBox<Room> cbShowRoom;
    @FXML private DatePicker dpShowDate;
    @FXML private TextField tfShowTime;
    @FXML private ComboBox<String> cbShowLanguage;
    @FXML private ComboBox<String> cbShowFormat;

    // ---------- Usuarios ----------
    @FXML private TableView<User> tvUsers;
    @FXML private TableColumn<User, Integer> colUserId;
    @FXML private TableColumn<User, String> colUserName;
    @FXML private TableColumn<User, String> colUserEmail;
    @FXML private TableColumn<User, String> colUserRole;
    @FXML private TableColumn<User, String> colUserActive;
    @FXML private ComboBox<Role> cbUserRole;
    @FXML private CheckBox chkUserActive;

    @FXML private Label lblStatus;

    private final MovieRepository movieRepository = new MovieRepository();
    private final ShowtimeRepository showtimeRepository = new ShowtimeRepository();
    private final CinemaRepository cinemaRepository = new CinemaRepository();
    private final UserRepository userRepository = new UserRepository();
    private final CatalogService catalogService = new CatalogService();

    @FXML
    private void initialize() {
        if (!AuthenticationService.isAdmin()) {
            lblStatus.setText("Acceso solo para administradores.");
            return;
        }
        configureMovieTable();
        configureShowtimeTable();
        configureUserTable();

        cbShowLanguage.setItems(FXCollections.observableArrayList("Español", "Subtitulada", "Inglés"));
        cbShowFormat.setItems(FXCollections.observableArrayList("2D", "3D", "IMAX", "4DX"));
        cbUserRole.setItems(FXCollections.observableArrayList(Role.values()));
        cbShowCinema.setOnAction(event -> {
            Cinema cinema = cbShowCinema.getValue();
            cbShowRoom.setItems(cinema == null ? FXCollections.observableArrayList()
                    : FXCollections.observableArrayList(cinema.getRooms()));
        });

        loadMovies();
        loadCinemas();
        loadShowtimes();
        loadUsers();
    }

    // =====================================================================
    //  PELÍCULAS
    // =====================================================================

    private void configureMovieTable() {
        colMovieId.setCellValueFactory(new PropertyValueFactory<>("idMovie"));
        colMovieTmdb.setCellValueFactory(new PropertyValueFactory<>("tmdbId"));
        colMovieTitle.setCellValueFactory(new PropertyValueFactory<>("title"));
        colMovieRating.setCellValueFactory(new PropertyValueFactory<>("rating"));
        colMovieDuration.setCellValueFactory(new PropertyValueFactory<>("duration"));
        tvMovies.getSelectionModel().selectedItemProperty().addListener((obs, old, movie) -> {
            if (movie != null) {
                tfMovieTitle.setText(movie.getTitle());
                tfMovieRating.setText(movie.getRating());
                tfMovieDuration.setText(String.valueOf(movie.getDuration()));
                taMovieSynopsis.setText(movie.getSynopsis());
            }
        });
    }

    private void loadMovies() {
        BackgroundTask.run(movieRepository::findAll,
                movies -> {
                    tvMovies.setItems(FXCollections.observableArrayList(movies));
                    cbShowMovie.setItems(FXCollections.observableArrayList(movies));
                },
                this::showError);
    }

    /** CREATE: importa de la API usando el id de TMDB. */
    @FXML
    private void handleImportMovie() {
        int tmdbId;
        try {
            tmdbId = Integer.parseInt(tfImportTmdbId.getText().trim());
        } catch (NumberFormatException e) {
            Alerts.warning("Importar", "Escribe el id numérico de TMDB (lo ves en la ficha o en la URL de themoviedb.org).");
            return;
        }
        lblStatus.setText("Importando...");
        BackgroundTask.run(() -> catalogService.importMovie(tmdbId),
                movie -> {
                    lblStatus.setText("Importada: " + movie.getTitle());
                    tfImportTmdbId.clear();
                    loadMovies();
                },
                this::showError);
    }

    /** Descarga el catálogo de géneros de TMDB a MySQL. */
    @FXML
    private void handleSyncGenres() {
        lblStatus.setText("Sincronizando géneros...");
        BackgroundTask.run(catalogService::syncGenres,
                count -> lblStatus.setText(count + " géneros sincronizados con la base de datos."),
                this::showError);
    }

    /** UPDATE */
    @FXML
    private void handleUpdateMovie() {
        Movie movie = tvMovies.getSelectionModel().getSelectedItem();
        if (movie == null) {
            Alerts.warning("Actualizar", "Selecciona una película de la tabla.");
            return;
        }
        int duration;
        try {
            duration = Integer.parseInt(tfMovieDuration.getText().trim());
            if (duration < 0) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException e) {
            Alerts.warning("Actualizar", "La duración debe ser un número de minutos.");
            return;
        }
        if (tfMovieTitle.getText().isBlank()) {
            Alerts.warning("Actualizar", "El título es obligatorio.");
            return;
        }
        movie.setTitle(tfMovieTitle.getText().trim());
        movie.setRating(tfMovieRating.getText().isBlank() ? "NR" : tfMovieRating.getText().trim());
        movie.setDuration(duration);
        movie.setSynopsis(taMovieSynopsis.getText());
        BackgroundTask.run(() -> {
                    movieRepository.update(movie);
                    return true;
                },
                ok -> {
                    lblStatus.setText("Película actualizada.");
                    loadMovies();
                },
                this::showError);
    }

    /** DELETE: la BD no deja borrar películas con funciones. */
    @FXML
    private void handleDeleteMovie() {
        Movie movie = tvMovies.getSelectionModel().getSelectedItem();
        if (movie == null) {
            Alerts.warning("Eliminar", "Selecciona una película de la tabla.");
            return;
        }
        if (!Alerts.confirm("Eliminar", "¿Eliminar \"" + movie.getTitle() + "\" de la cartelera?")) {
            return;
        }
        BackgroundTask.run(() -> {
                    movieRepository.delete(movie.getIdMovie());
                    return true;
                },
                ok -> {
                    lblStatus.setText("Película eliminada.");
                    clearMovieForm();
                    loadMovies();
                },
                this::showError);
    }

    private void clearMovieForm() {
        tfMovieTitle.clear();
        tfMovieRating.clear();
        tfMovieDuration.clear();
        taMovieSynopsis.clear();
    }

    // =====================================================================
    //  FUNCIONES
    // =====================================================================

    private void configureShowtimeTable() {
        colShowId.setCellValueFactory(new PropertyValueFactory<>("idShowtime"));
        colShowMovie.setCellValueFactory(new PropertyValueFactory<>("movieTitle"));
        colShowCinema.setCellValueFactory(new PropertyValueFactory<>("cinemaName"));
        colShowRoom.setCellValueFactory(new PropertyValueFactory<>("roomName"));
        colShowDate.setCellValueFactory(new PropertyValueFactory<>("date"));
        colShowTime.setCellValueFactory(new PropertyValueFactory<>("time"));
        colShowLanguage.setCellValueFactory(new PropertyValueFactory<>("language"));
        colShowFormat.setCellValueFactory(new PropertyValueFactory<>("format"));
        tvShowtimes.getSelectionModel().selectedItemProperty().addListener((obs, old, s) -> {
            if (s != null) {
                fillShowtimeForm(s);
            }
        });
    }

    private void loadShowtimes() {
        BackgroundTask.run(showtimeRepository::findAll,
                list -> tvShowtimes.setItems(FXCollections.observableArrayList(list)),
                this::showError);
    }

    private void loadCinemas() {
        BackgroundTask.run(cinemaRepository::findAllWithRooms,
                cinemas -> cbShowCinema.setItems(FXCollections.observableArrayList(cinemas)),
                this::showError);
    }

    /** Pasa los datos de la función seleccionada al formulario. */
    private void fillShowtimeForm(Showtime s) {
        selectById(cbShowMovie, s.getMovie().getIdMovie());
        for (Cinema cinema : cbShowCinema.getItems()) {
            if (cinema.getIdCinema() == s.getRoom().getCinema().getIdCinema()) {
                cbShowCinema.setValue(cinema);
                cbShowRoom.setItems(FXCollections.observableArrayList(cinema.getRooms()));
                for (Room room : cinema.getRooms()) {
                    if (room.getIdRoom() == s.getRoom().getIdRoom()) {
                        cbShowRoom.setValue(room);
                    }
                }
            }
        }
        dpShowDate.setValue(s.getDate());
        tfShowTime.setText(s.getTime().toString());
        cbShowLanguage.setValue(s.getLanguage());
        cbShowFormat.setValue(s.getFormat());
    }

    private void selectById(ComboBox<Movie> combo, int idMovie) {
        for (Movie movie : combo.getItems()) {
            if (movie.getIdMovie() == idMovie) {
                combo.setValue(movie);
                return;
            }
        }
    }

    /** Lee el formulario y crea un objeto Showtime, o devuelve null si hay errores. */
    private Showtime readShowtimeForm() {
        if (cbShowMovie.getValue() == null || cbShowRoom.getValue() == null || dpShowDate.getValue() == null
                || cbShowLanguage.getValue() == null || cbShowFormat.getValue() == null) {
            Alerts.warning("Función", "Completa película, cine, sala, fecha, hora, idioma y formato.");
            return null;
        }
        LocalTime time;
        try {
            time = LocalTime.parse(tfShowTime.getText().trim());
        } catch (DateTimeParseException e) {
            Alerts.warning("Función", "Escribe la hora en formato HH:mm, por ejemplo 18:30.");
            return null;
        }
        if (dpShowDate.getValue().isBefore(LocalDate.now())) {
            Alerts.warning("Función", "La fecha de la función no puede ser anterior a hoy.");
            return null;
        }
        return new Showtime(dpShowDate.getValue(), time, cbShowLanguage.getValue(), cbShowFormat.getValue(),
                cbShowMovie.getValue(), cbShowRoom.getValue());
    }

    /** CREATE */
    @FXML
    private void handleInsertShowtime() {
        Showtime showtime = readShowtimeForm();
        if (showtime == null) {
            return;
        }
        BackgroundTask.run(() -> showtimeRepository.insert(showtime),
                id -> {
                    lblStatus.setText("Función #" + id + " creada.");
                    loadShowtimes();
                },
                this::showError);
    }

    /** UPDATE */
    @FXML
    private void handleUpdateShowtime() {
        Showtime selected = tvShowtimes.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Alerts.warning("Función", "Selecciona una función de la tabla.");
            return;
        }
        Showtime showtime = readShowtimeForm();
        if (showtime == null) {
            return;
        }
        showtime.setIdShowtime(selected.getIdShowtime());
        BackgroundTask.run(() -> {
                    showtimeRepository.update(showtime);
                    return true;
                },
                ok -> {
                    lblStatus.setText("Función actualizada.");
                    loadShowtimes();
                },
                this::showError);
    }

    /** DELETE: la BD no deja borrar funciones con boletos vendidos. */
    @FXML
    private void handleDeleteShowtime() {
        Showtime selected = tvShowtimes.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Alerts.warning("Función", "Selecciona una función de la tabla.");
            return;
        }
        if (!Alerts.confirm("Eliminar función", "¿Eliminar la función #" + selected.getIdShowtime() + "?")) {
            return;
        }
        BackgroundTask.run(() -> {
                    showtimeRepository.delete(selected.getIdShowtime());
                    return true;
                },
                ok -> {
                    lblStatus.setText("Función eliminada.");
                    handleClearShowtime();
                    loadShowtimes();
                },
                this::showError);
    }

    @FXML
    private void handleClearShowtime() {
        tvShowtimes.getSelectionModel().clearSelection();
        cbShowMovie.setValue(null);
        cbShowCinema.setValue(null);
        cbShowRoom.setValue(null);
        dpShowDate.setValue(null);
        tfShowTime.clear();
        cbShowLanguage.setValue(null);
        cbShowFormat.setValue(null);
    }

    // =====================================================================
    //  USUARIOS
    // =====================================================================

    private void configureUserTable() {
        colUserId.setCellValueFactory(new PropertyValueFactory<>("idUser"));
        colUserName.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        colUserEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colUserRole.setCellValueFactory(new PropertyValueFactory<>("roleText"));
        colUserActive.setCellValueFactory(new PropertyValueFactory<>("activeText"));
        tvUsers.getSelectionModel().selectedItemProperty().addListener((obs, old, user) -> {
            if (user != null) {
                cbUserRole.setValue(user.getRole());
                chkUserActive.setSelected(user.getAccount().isActive());
            }
        });
    }

    private void loadUsers() {
        BackgroundTask.run(userRepository::findAll,
                users -> tvUsers.setItems(FXCollections.observableArrayList(users)),
                this::showError);
    }

    /** UPDATE: rol y estado de la cuenta. */
    @FXML
    private void handleSaveUser() {
        User user = tvUsers.getSelectionModel().getSelectedItem();
        if (user == null || cbUserRole.getValue() == null) {
            Alerts.warning("Usuarios", "Selecciona un usuario y su rol.");
            return;
        }
        if (isCurrentUser(user) && (cbUserRole.getValue() != Role.ADMIN || !chkUserActive.isSelected())) {
            Alerts.warning("Usuarios", "No puedes quitarte el rol de administrador ni desactivar tu propia cuenta.");
            return;
        }
        Role role = cbUserRole.getValue();
        boolean active = chkUserActive.isSelected();
        BackgroundTask.run(() -> {
                    userRepository.updateStatusAndRole(user.getIdUser(), active, role);
                    return true;
                },
                ok -> {
                    lblStatus.setText("Usuario actualizado.");
                    loadUsers();
                },
                this::showError);
    }

    /** DELETE */
    @FXML
    private void handleDeleteUser() {
        User user = tvUsers.getSelectionModel().getSelectedItem();
        if (user == null) {
            Alerts.warning("Usuarios", "Selecciona un usuario.");
            return;
        }
        if (isCurrentUser(user)) {
            Alerts.warning("Usuarios", "No puedes eliminar tu propia cuenta desde aquí.");
            return;
        }
        if (!Alerts.confirm("Eliminar usuario", "¿Eliminar a " + user.getFullName() + " y sus compras?")) {
            return;
        }
        BackgroundTask.run(() -> {
                    userRepository.delete(user.getIdUser());
                    return true;
                },
                ok -> {
                    lblStatus.setText("Usuario eliminado.");
                    loadUsers();
                },
                this::showError);
    }

    private boolean isCurrentUser(User user) {
        User current = AuthenticationService.getCurrentUser();
        return current != null && current.getIdUser() == user.getIdUser();
    }

    // =====================================================================

    private void showError(Throwable error) {
        lblStatus.setText("");
        Alerts.error("Error", BackgroundTask.friendlyMessage(error));
    }

    @FXML
    private void handleBack() {
        Navigator.goTo("billboard.fxml", "Cinemex - Cartelera");
    }
}
