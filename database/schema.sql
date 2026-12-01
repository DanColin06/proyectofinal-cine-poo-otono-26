-- =====================================================================
--  Cinemex POO - Esquema de base de datos (MySQL 8)
--  Crea todas las tablas. Docker lo ejecuta automáticamente la primera
--  vez que se crea el contenedor (carpeta /docker-entrypoint-initdb.d).
--  Las tablas usan los mismos nombres (en inglés) que las clases del UML.
-- =====================================================================

SET NAMES utf8mb4;

CREATE DATABASE IF NOT EXISTS cinemex
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_0900_ai_ci;

USE cinemex;

-- ---------------------------------------------------------------------
--  User y Account (módulo Cinemex Loop)
--  User guarda los datos de la persona; Account guarda las credenciales.
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS users (
    id_user      INT AUTO_INCREMENT PRIMARY KEY,
    first_names  VARCHAR(80)  NOT NULL,
    last_names   VARCHAR(120) NOT NULL,
    phone        VARCHAR(20),
    birth_date   DATE,
    role         ENUM('CUSTOMER','ADMIN') NOT NULL DEFAULT 'CUSTOMER',
    created_at   TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS accounts (
    id_account     INT AUTO_INCREMENT PRIMARY KEY,
    id_user        INT          NOT NULL,
    email          VARCHAR(120) NOT NULL,
    password_hash  CHAR(64)     NOT NULL,           -- SHA-256 en hexadecimal (RNF03)
    salt           VARCHAR(32)  NOT NULL,
    active         BOOLEAN      NOT NULL DEFAULT TRUE,
    CONSTRAINT uq_accounts_email UNIQUE (email),     -- RN01: correo único
    CONSTRAINT uq_accounts_user  UNIQUE (id_user),   -- relación 1 a 1 con users
    CONSTRAINT fk_accounts_user FOREIGN KEY (id_user)
        REFERENCES users (id_user) ON DELETE CASCADE
);

-- ---------------------------------------------------------------------
--  Movie (se importan desde la API; TMDB es el catálogo)
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS genres (
    id_genre  INT PRIMARY KEY,                 -- mismo id que TMDB
    name      VARCHAR(60) NOT NULL
);

CREATE TABLE IF NOT EXISTS movies (
    id_movie      INT AUTO_INCREMENT PRIMARY KEY,
    tmdb_id       INT          NOT NULL,
    title         VARCHAR(200) NOT NULL,
    synopsis      TEXT,
    duration      INT          NOT NULL DEFAULT 0,   -- minutos
    rating        VARCHAR(10)  NOT NULL DEFAULT 'NR', -- clasificación (A, B, B15, C...)
    poster_url    VARCHAR(300),
    release_date  DATE,
    CONSTRAINT uq_movies_tmdb UNIQUE (tmdb_id)       -- no guardar la misma película dos veces
);

CREATE TABLE IF NOT EXISTS movie_genres (
    id_movie  INT NOT NULL,
    id_genre  INT NOT NULL,
    PRIMARY KEY (id_movie, id_genre),
    CONSTRAINT fk_mg_movie FOREIGN KEY (id_movie)
        REFERENCES movies (id_movie) ON DELETE CASCADE,
    CONSTRAINT fk_mg_genre FOREIGN KEY (id_genre)
        REFERENCES genres (id_genre)
);

-- ---------------------------------------------------------------------
--  Cinema, Room y Seat
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS cinemas (
    id_cinema  INT AUTO_INCREMENT PRIMARY KEY,
    name       VARCHAR(100) NOT NULL,
    address    VARCHAR(200) NOT NULL
);

CREATE TABLE IF NOT EXISTS rooms (
    id_room    INT AUTO_INCREMENT PRIMARY KEY,
    id_cinema  INT NOT NULL,
    number     INT NOT NULL,
    CONSTRAINT uq_rooms_cinema_number UNIQUE (id_cinema, number),
    CONSTRAINT fk_rooms_cinema FOREIGN KEY (id_cinema)
        REFERENCES cinemas (id_cinema) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS seats (
    id_seat   INT AUTO_INCREMENT PRIMARY KEY,
    id_room   INT         NOT NULL,
    seat_row  CHAR(1)     NOT NULL,              -- "row" es palabra reservada en MySQL
    number    INT         NOT NULL,
    type      VARCHAR(20) NOT NULL DEFAULT 'STANDARD',
    CONSTRAINT uq_seats_place UNIQUE (id_room, seat_row, number),
    CONSTRAINT fk_seats_room FOREIGN KEY (id_room)
        REFERENCES rooms (id_room) ON DELETE CASCADE
);

-- ---------------------------------------------------------------------
--  Showtime (función). RN04: una película, una sala y un horario.
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS showtimes (
    id_showtime  INT AUTO_INCREMENT PRIMARY KEY,
    id_movie     INT  NOT NULL,
    id_room      INT  NOT NULL,
    show_date    DATE NOT NULL,
    show_time    TIME NOT NULL,
    language     VARCHAR(30) NOT NULL,
    format       VARCHAR(10) NOT NULL DEFAULT '2D',
    CONSTRAINT uq_showtimes_room_slot UNIQUE (id_room, show_date, show_time),
    CONSTRAINT fk_showtimes_movie FOREIGN KEY (id_movie)
        REFERENCES movies (id_movie) ON DELETE RESTRICT,
    CONSTRAINT fk_showtimes_room FOREIGN KEY (id_room)
        REFERENCES rooms (id_room) ON DELETE RESTRICT
);

-- ---------------------------------------------------------------------
--  Purchase, Ticket y Payment
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS purchases (
    id_purchase    INT AUTO_INCREMENT PRIMARY KEY,
    id_user        INT NOT NULL,
    id_showtime    INT NOT NULL,
    purchase_date  DATE NOT NULL,
    total          DECIMAL(8,2) NOT NULL,
    status         ENUM('PENDING','CONFIRMED','REJECTED') NOT NULL DEFAULT 'PENDING',
    CONSTRAINT fk_purchases_user FOREIGN KEY (id_user)
        REFERENCES users (id_user) ON DELETE CASCADE,
    CONSTRAINT fk_purchases_showtime FOREIGN KEY (id_showtime)
        REFERENCES showtimes (id_showtime) ON DELETE RESTRICT
);

CREATE TABLE IF NOT EXISTS tickets (
    id_ticket    INT AUTO_INCREMENT PRIMARY KEY,
    id_purchase  INT NOT NULL,
    id_showtime  INT NOT NULL,
    id_seat      INT NOT NULL,
    type         ENUM('ADULT','CHILD','SENIOR') NOT NULL,
    price        DECIMAL(6,2) NOT NULL,
    -- RN05: un asiento no se puede vender dos veces para la misma función
    CONSTRAINT uq_tickets_showtime_seat UNIQUE (id_showtime, id_seat),
    CONSTRAINT fk_tickets_purchase FOREIGN KEY (id_purchase)
        REFERENCES purchases (id_purchase) ON DELETE CASCADE,
    CONSTRAINT fk_tickets_showtime FOREIGN KEY (id_showtime)
        REFERENCES showtimes (id_showtime) ON DELETE RESTRICT,
    CONSTRAINT fk_tickets_seat FOREIGN KEY (id_seat)
        REFERENCES seats (id_seat) ON DELETE RESTRICT
);

CREATE TABLE IF NOT EXISTS payments (
    id_payment   INT AUTO_INCREMENT PRIMARY KEY,
    id_purchase  INT NOT NULL,
    method       VARCHAR(20)  NOT NULL,   -- CARD, PAYPAL o MOVIECARD (nunca datos bancarios)
    amount       DECIMAL(8,2) NOT NULL,
    status       ENUM('APPROVED','REJECTED') NOT NULL,
    CONSTRAINT uq_payments_purchase UNIQUE (id_purchase),
    CONSTRAINT fk_payments_purchase FOREIGN KEY (id_purchase)
        REFERENCES purchases (id_purchase) ON DELETE CASCADE
);
