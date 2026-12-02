USE cinemex;

INSERT INTO cinemas (id_cinema, name, address) VALUES
  (4, 'Cinemex Reforma',       'Paseo de la Reforma, Cuauhtémoc, CDMX'),
  (5, 'Cinemex Insurgentes',   'Av. Insurgentes Sur, Benito Juárez, CDMX'),
  (6, 'Cinemex Satélite',      'Ciudad Satélite, Naucalpan, Edo. de México'),
  (7, 'Cinemex Guadalajara',   'Zapopan, Jalisco'),
  (8, 'Cinemex Monterrey',     'San Pedro Garza García, Nuevo León'),
  (9, 'Cinemex Puebla',        'Angelópolis, Puebla');

INSERT INTO rooms (id_room, id_cinema, number) VALUES
  (7, 4, 1), (8, 4, 2),
  (9, 5, 1), (10, 5, 2),
  (11, 6, 1), (12, 6, 2),
  (13, 7, 1), (14, 7, 2),
  (15, 8, 1), (16, 8, 2),
  (17, 9, 1), (18, 9, 2);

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
WHERE r.id_room BETWEEN 7 AND 18
ORDER BY r.id_room, rn.n, sn.n;

SELECT COUNT(*) AS cines FROM cinemas;
SELECT COUNT(*) AS asientos FROM seats;
