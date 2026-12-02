-- =====================================================================
--  Cinemex POO - Datos de prueba
--  9 cines (CDMX, Edo. de México, Guadalajara, Monterrey y Puebla), 2 salas por
--  cine, asientos, géneros y usuarios (un admin y un cliente).
--  Los cines son datos de prueba para el proyecto académico.
--  Las películas NO se capturan a mano: el administrador las importa
--  desde la API dentro de la aplicación.
-- =====================================================================

SET NAMES utf8mb4;

USE cinemex;

-- ---------------------------------------------------------------------
--  Usuarios de prueba. La contraseña se guarda como SHA-256(salt + contraseña).
--    admin@cinemex.com    / admin123    -> ADMIN
--    cliente@cinemex.com  / cliente123  -> CUSTOMER
-- ---------------------------------------------------------------------
INSERT INTO users (id_user, first_names, last_names, phone, birth_date, role) VALUES
  (1, 'Administrador', 'Cinemex',   '5555555555', '1990-01-01', 'ADMIN'),
  (2, 'Cliente',       'De Prueba', '5511223344', '2003-05-20', 'CUSTOMER');

INSERT INTO accounts (id_user, email, password_hash, salt, active) VALUES
  (1, 'admin@cinemex.com',
      'aaaac88190ad78f93c109550c4bf4ddfc04e7357e2e2811edb42a00d584aa655', 'c1n3mexAdm1nSalt', TRUE),
  (2, 'cliente@cinemex.com',
      'fc031b2385b65e1aa118f677c454a58bdb14302f1c6fbc1a20eeac3f030afb4f', 'd3m0Cl13nt3Salt', TRUE);

-- ---------------------------------------------------------------------
--  Catálogo de géneros (mismos id que TMDB). La app los puede volver a
--  sincronizar desde la API con el botón "Sincronizar géneros" del admin.
-- ---------------------------------------------------------------------
INSERT INTO genres (id_genre, name) VALUES
  (28, 'Acción'), (12, 'Aventura'), (16, 'Animación'), (35, 'Comedia'),
  (80, 'Crimen'), (99, 'Documental'), (18, 'Drama'), (10751, 'Familia'),
  (14, 'Fantasía'), (36, 'Historia'), (27, 'Terror'), (10402, 'Música'),
  (9648, 'Misterio'), (10749, 'Romance'), (878, 'Ciencia ficción'),
  (10770, 'Película de TV'), (53, 'Suspense'), (10752, 'Bélica'), (37, 'Western');

-- ---------------------------------------------------------------------
--  Cinemas y Rooms
-- ---------------------------------------------------------------------
INSERT INTO cinemas (id_cinema, name, address) VALUES
  (1, 'Cinemex Santa Fe',      'Santa Fe, Cuajimalpa, CDMX'),
  (2, 'Cinemex Antara',        'Polanco, Miguel Hidalgo, CDMX'),
  (3, 'Cinemex Universidad',   'Coyoacán, CDMX'),
  (4, 'Cinemex Reforma',       'Paseo de la Reforma, Cuauhtémoc, CDMX'),
  (5, 'Cinemex Insurgentes',   'Av. Insurgentes Sur, Benito Juárez, CDMX'),
  (6, 'Cinemex Satélite',      'Ciudad Satélite, Naucalpan, Edo. de México'),
  (7, 'Cinemex Guadalajara',   'Zapopan, Jalisco'),
  (8, 'Cinemex Monterrey',     'San Pedro Garza García, Nuevo León'),
  (9, 'Cinemex Puebla',        'Angelópolis, Puebla');

INSERT INTO rooms (id_room, id_cinema, number) VALUES
  (1, 1, 1), (2, 1, 2),
  (3, 2, 1), (4, 2, 2),
  (5, 3, 1), (6, 3, 2),
  (7, 4, 1), (8, 4, 2),
  (9, 5, 1), (10, 5, 2),
  (11, 6, 1), (12, 6, 2),
  (13, 7, 1), (14, 7, 2),
  (15, 8, 1), (16, 8, 2),
  (17, 9, 1), (18, 9, 2);

-- ---------------------------------------------------------------------
--  Seats: 8 filas (A-H) x 12 asientos por sala = 96 por sala.
--  Se generan con una consulta recursiva para no escribir 576 líneas.
--  En la fila A, los asientos 1 y 2 son para personas con discapacidad.
-- ---------------------------------------------------------------------
INSERT INTO seats (id_room, seat_row, number, type)
WITH RECURSIVE
  row_numbers (n)  AS (SELECT 0 UNION ALL SELECT n + 1 FROM row_numbers  WHERE n < 7),
  seat_numbers (n) AS (SELECT 1 UNION ALL SELECT n + 1 FROM seat_numbers WHERE n < 12)
SELECT r.id_room,
       CHAR(65 + rn.n USING utf8mb4),
       sn.n,
       CASE WHEN rn.n = 0 AND sn.n <= 2 THEN 'ACCESSIBLE' ELSE 'STANDARD' END
FROM rooms r
CROSS JOIN row_numbers rn
CROSS JOIN seat_numbers sn
ORDER BY r.id_room, rn.n, sn.n;
