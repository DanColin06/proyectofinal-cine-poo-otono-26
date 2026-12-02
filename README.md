# Cinemex POO · Proyecto final

Clon académico de la plataforma de **Cinemex**, hecho en Java con Programación Orientada a Objetos.

- **Alumna:** Daniela Yazeth Colin Azucena
- **Materia:** Programación Orientada a Objetos, Universidad Iberoamericana
- **Profesor:** Emmanuel López

La aplicación tiene dos módulos, como se definió en la Entrega 1:

- **Cartelera:** películas populares, en cartelera y próximos estrenos, búsqueda por título, filtro por género, ficha de la película y compra de boletos (función, asientos, tipo de boleto y pago simulado).
- **Cinemex Loop:** registro, inicio de sesión con contraseña protegida, consulta y edición de la cuenta, historial de compras y cierre de sesión.

Hay dos tipos de usuario:

| Rol | Qué puede hacer |
|---|---|
| **Cliente** | Ver la cartelera, comprar boletos, ver o cancelar sus compras, editar sus datos, cambiar su contraseña y eliminar su cuenta |
| **Administrador** | Todo lo anterior, más importar películas de la API, sincronizar géneros, hacer el CRUD de películas y funciones, y administrar usuarios (rol, activar o desactivar, eliminar) |

---

## Tecnologías

| Componente | Herramienta |
|---|---|
| Lenguaje | Java 17 |
| Construcción | Maven, con patrón MVC |
| Interfaz gráfica | JavaFX 21, con vistas FXML editables en Scene Builder |
| Base de datos | MySQL 8 en un contenedor de Docker (puerto 3308), revisada con DBeaver |
| Catálogo | API de películas del grupo (TMDB), más TMDB directo para búsqueda y géneros |
| JSON | Gson |
| Peticiones HTTP | `java.net.http.HttpClient` |

---

## Estructura del proyecto

```
proyectofinal-cine-poo-otono-26/
├── pom.xml
├── docker-compose.yml            ← levanta MySQL
├── .env.example                  ← copiar como .env (contraseñas de Docker)
├── config.example.properties     ← copiar como config.properties (BD y llaves)
├── database/
│   ├── schema.sql                ← crea todas las tablas
│   ├── data.sql                  ← 9 cines, salas, asientos, géneros y usuarios de prueba
│   └── mas-cines.sql             ← agrega los cines 4 a 9 a una base que ya existía
├── scripts/
│   ├── levantar-mysql.sh         ← macOS / Linux
│   └── levantar-mysql.bat        ← Windows
├── docs/
│   ├── diagrama-clases.png       ← UML actualizado (imagen)
│   └── diagrama-clases.md        ← UML en Mermaid y equivalencias español → inglés
└── src/main/
    ├── java/com/cinemex/
    │   ├── Main.java             ← extiende Application
    │   ├── Launcher.java         ← para el botón Run del IDE
    │   ├── model/                ← clases del UML (Movie, Showtime, Ticket...)
    │   ├── controllers/          ← un controlador por pantalla
    │   ├── service/              ← AuthenticationService, PurchaseService, CatalogService
    │   ├── repository/           ← acceso a MySQL (JDBC + PreparedStatement)
    │   ├── api/                  ← clientes HTTP de la API y de TMDB
    │   └── util/                 ← configuración, hash de contraseñas, navegación
    └── resources/
        ├── views/                ← archivos .fxml (Scene Builder)
        ├── css/styles.css
        └── images/tmdb-logo.png  ← logotipo oficial de TMDB
```

**MVC:**
- **Vista:** los archivos `.fxml`.
- **Controlador:** las clases del paquete `controllers`. Solo responden a la interfaz.
- **Modelo:** las clases de `model`. La lógica de negocio está en `service`, y el acceso a datos en `repository` y `api`.

El JSON de la API nunca llega a las vistas: los clientes de `api` lo convierten en objetos del modelo.

---

## Cómo ejecutarlo

### 1. Requisitos
- JDK 17 o superior (`java -version`)
- Maven (`mvn -v`)
- Docker Desktop
- DBeaver, para revisar la base de datos
- Azure Functions Core Tools, para encender la API de películas del grupo
- Gluon Scene Builder (opcional), para editar las pantallas `.fxml`

### 2. Levantar MySQL en Docker
```bash
# En la carpeta del proyecto
cp .env.example .env              # en Windows: copy .env.example .env
# Edita .env y cambia las contraseñas
docker compose up -d
docker compose ps                 # debe decir "running"
```
También puedes usar el script: `sh scripts/levantar-mysql.sh` (Mac) o `scripts\levantar-mysql.bat` (Windows).

La **primera vez**, Docker ejecuta `database/schema.sql` y `database/data.sql` automáticamente.
Si cambias los scripts y quieres empezar de cero, borra el volumen con `docker compose down -v` y vuelve a hacer `docker compose up -d`. Ojo: esto borra todos los datos.

### 3. Conectarse con DBeaver
1. **Nueva conexión** → **MySQL**.
2. Host: `127.0.0.1` · Puerto: `3308` · Base de datos: `cinemex`.
3. Usuario y contraseña: los de `MYSQL_USER` y `MYSQL_PASSWORD` de tu `.env`. También puedes usar `root` con `MYSQL_ROOT_PASSWORD`.
4. En **Driver properties** pon `allowPublicKeyRetrieval = true` y `useSSL = false`.
5. **Test Connection** → **Finish**. Deberías ver las tablas `users`, `accounts`, `movies`, `showtimes`, `tickets`, etc.

### 4. Encender la API de películas del grupo
La API del grupo ([choni1985/cinemecz](https://github.com/choni1985/cinemecz)) es una Azure Function que consulta TMDB. Requiere [Azure Functions Core Tools](https://learn.microsoft.com/azure/azure-functions/functions-run-local) (`func --version`).
```bash
cd cinemecz/cinemex
mvn clean package -U
cd target/azure-functions/tmdb-app
func host start
```
Deja esa terminal abierta y comprueba en el navegador `http://localhost:7071/api/peliculas/populares`.
Si la API no está encendida, la app usa TMDB directo como respaldo (ver "Integración con la API de películas").

### 5. Configurar credenciales
```bash
cp config.example.properties config.properties
```
Llena `config.properties`:
- `db.user` y `db.password`: los mismos de tu `.env`.
- `api.url`: la URL de la API del grupo, por ejemplo `http://localhost:7071/api/peliculas`.
- `tmdb.token` (token de lectura) o `tmdb.apikey`: tu llave personal de TMDB, para la búsqueda, los géneros y el respaldo.

`config.properties` y `.env` están en el `.gitignore`: **no se suben a GitHub**.

### 6. Ejecutar
```bash
mvn clean javafx:run
```

### Usuarios de prueba
| Rol | Correo | Contraseña |
|---|---|---|
| Administrador | `admin@cinemex.com` | `admin123` |
| Cliente | `cliente@cinemex.com` | `cliente123` |

Las contraseñas se guardan como **hash SHA-256 con salt**, nunca en texto plano.

### Recorrido sugerido para probar
1. Entra como **admin**.
2. En la cartelera abre una película → **Importar a la cartelera**.
3. Ve a **Administración → Funciones** → crea una función para esa película.
4. Cierra sesión y entra como **cliente** (o regístrate).
5. Sección **Funciones en Cinemex** → abre la película → **Comprar boletos**.
6. Elige la función, los asientos y los boletos, y paga con la tarjeta de prueba `4111111111111111`. Una tarjeta que termina en `0000` simula un pago rechazado.
7. Revisa tu compra en **Mi cuenta**, y en DBeaver las tablas `purchases`, `tickets` y `payments`.

---

## Integración con la API de películas

| Funcionalidad | Endpoint de TMDB | Cómo se consume | Dónde se usa |
|---|---|---|---|
| Populares | `/3/movie/popular` | API del grupo `GET /populares?page=N` | Sección "Populares" |
| En cartelera | `/3/movie/now_playing` | API del grupo `GET /cartelera?page=N` | Sección "En cartelera" |
| Próximos estrenos | `/3/movie/upcoming` | API del grupo `GET /proximos-estrenos?page=N` | Sección "Próximamente" |
| Detalle | `/3/movie/{movie_id}` | API del grupo `GET /{id}` | Ficha de la película |
| Buscar | `/3/search/movie` | TMDB directo (`TmdbClient`) | Barra de búsqueda |
| Géneros | `/3/genre/movie/list` | TMDB directo (`TmdbClient`) | Filtro y botón "Sincronizar géneros" (tabla `genres`) |

La API del grupo todavía no tiene búsqueda ni géneros. Por eso esos dos endpoints se piden directo a TMDB con mi llave personal.

**Respaldo:** `TmdbClient` implementa también populares, cartelera, próximos estrenos y detalle directo contra TMDB. Si `api.url` está vacío en `config.properties`, o si la API del grupo no responde, la app usa TMDB directo, como permite el documento de requisitos ("vamos a conectarnos directamente a la página"). `CatalogService` elige la fuente, y los controladores no se enteran de dónde vienen los datos.

- Todo se pide en español (`language=es-MX`). Cartelera y próximos estrenos usan `region=MX`.
- **Paginación:** botones "Anterior" y "Siguiente" en la cartelera.
- **Pósters:** `https://image.tmdb.org/t/p/w500` + `poster_path`.
- **Segundo plano:** todas las llamadas usan `Task` de JavaFX (`util/BackgroundTask`), así la ventana no se congela.
- **Errores:** sin internet, llave inválida, API apagada o búsqueda sin resultados muestran una alerta con un mensaje claro.
- **TMDB y la base de datos:** TMDB es el catálogo; MySQL es la cartelera del cine. Antes de programar funciones, el admin importa la película. `movies.tmdb_id` es `UNIQUE`, así que no se puede guardar dos veces.

---

## Base de datos

Tablas: `users`, `accounts`, `genres`, `movies`, `movie_genres`, `cinemas`, `rooms`, `seats`, `showtimes`, `purchases`, `tickets` y `payments`.

Restricciones que aplican las reglas de negocio de la Entrega 1:

| Regla | Cómo se garantiza |
|---|---|
| RN01 Correo único | `UNIQUE (email)` en `accounts`, más una validación en `AuthenticationService` |
| RN02 Validación de credenciales | `Account.validateCredentials()` compara hashes SHA-256 |
| RN03 Sesión para comprar | `AuthenticationService.verifySession()` en `PurchaseService` |
| RN04 Función con película, sala y horario | Llaves foráneas, más `UNIQUE (id_room, show_date, show_time)` |
| RN05 Un asiento no se vende dos veces | `UNIQUE (id_showtime, id_seat)` en `tickets`, más una revalidación antes de confirmar |
| RN06 Al menos un boleto, un asiento por boleto | `Purchase.isValid()` y `Purchase.addTicket()` |
| RN07 Total | `Purchase.calculateTotal()` (polimorfismo con los tipos de boleto) |
| RN08 Solo se confirma con pago aprobado | `Payment.simulatePayment()` → `Purchase.confirm()` |
| RN09 Se conserva la compra | Transacción que guarda `purchases`, `tickets` y `payments` juntas |
| RN10 Cierre de sesión | `AuthenticationService.logout()` |

---

## Cambios respecto al diseño

El código respeta las clases, atributos y métodos del diagrama de clases de la Entrega 1. El diagrama actualizado está en [`docs/diagrama-clases.png`](docs/diagrama-clases.png) (en verde lo que cambió) y en [`docs/diagrama-clases.md`](docs/diagrama-clases.md), que trae la tabla de equivalencias español → inglés.

![Diagrama de clases actualizado](docs/diagrama-clases.png)

### Cambios en las clases del diseño
| # | Clase (Entrega 1 → código) | Qué cambió | Por qué |
|---|---|---|---|
| 1 | Todas | Nombres en inglés (Pelicula → `Movie`, Funcion → `Showtime`, Sala → `Room`, Boleto → `Ticket`, Compra → `Purchase`, Pago → `Payment`, Usuario → `User`, Cuenta → `Account`, Cine → `Cinema`, Asiento → `Seat`, Cartelera → `Billboard`, ServicioAutenticacion → `AuthenticationService`). Las tablas de MySQL usan los mismos nombres. | Convención de la industria y del código de ejemplo de la clase. |
| 2 | Boleto → `Ticket` | Ahora es **abstracta** con tres hijas: `AdultTicket`, `ChildTicket`, `SeniorTicket`. Cada una sobrescribe `getBasePrice()` (`@Override`); se agregó `getDisplayName()`. Se conservan `idTicket`, `type`, `price`, `seat`. | Los tres tipos de boleto del análisis de Cinemex. Aplica **herencia, abstracción y polimorfismo**: `Purchase.calculateTotal()` suma una `List<Ticket>` sin saber el tipo de cada boleto. |
| 3 | Pelicula → `Movie` | Nuevos atributos: `tmdbId`, `posterUrl`, `releaseDate`, `voteAverage`, `genres`. | El catálogo viene de la API: el `tmdb_id` evita duplicar películas y el póster se muestra en la interfaz. |
| 4 | — → `Genre` (nueva) | Clase y tabla `genres` (más `movie_genres`). | Requisito: catálogo de géneros en la BD y filtro por género. |
| 5 | Cartelera → `Billboard` | Atributos `page` y `totalPages`; métodos de apoyo `hasNextPage()` / `hasPreviousPage()`. | La API responde paginado y la app debe permitir ver la siguiente página. |
| 6 | Usuario → `User` | Atributo `role` con el enum nuevo `Role` (`CUSTOMER`, `ADMIN`). | La aplicación necesita un administrador que importe películas y programe funciones. |
| 7 | Cuenta → `Account` | Atributos `idAccount` y `salt`; `updateCredentials()` recibe la nueva contraseña. | Para guardar la contraseña como hash SHA-256 con salt (RNF03) y poder identificar la cuenta en la BD. |
| 8 | Pago → `Payment` | Sobrecarga `simulatePayment(method, amount, data)`. | Valida el número de tarjeta, el correo de PayPal o la MovieCard sin guardarlos. Ejemplo de **sobrecarga**. |
| 9 | Funcion → `Showtime`, Sala → `Room`, Cine → `Cinema` | Las asociaciones del diagrama ahora son atributos: `Showtime.movie`, `Showtime.room`, `Showtime.occupiedSeatIds`, `Room.cinema`, `Room.seats`, `Cinema.rooms`. | En el diagrama eran solo líneas; en código se necesitan para consultar asientos y salas (RN05). |
| 10 | ServicioAutenticacion → `AuthenticationService` | Método nuevo `changePassword(current, new)`. | El usuario puede cambiar su contraseña desde "Mi cuenta". |
| 11 | Varias | Métodos de apoyo sin lógica de negocio: getters/setters, `getLabel()`, `getFullName()`, `isAdmin()`, `isValid()`, `getSeatsText()` y getters para las columnas de las tablas. | Los usa la interfaz (TableView) y no cambian el diseño. |

### Clases de soporte (arquitectura MVC)
No son entidades del dominio; separan responsabilidades (principio SRP visto en clase):

| Paquete | Clases | Responsabilidad |
|---|---|---|
| `controllers` | `LoginController`, `RegisterController`, `BillboardController`, `MovieDetailController`, `PurchaseController`, `AccountController`, `AdminController`, `AboutController` | Un controlador por pantalla FXML. |
| `service` | `PurchaseService` | Sigue el diagrama de secuencia de compra de la Entrega 1: verificar sesión → revalidar asientos → total → pago → confirmar. |
| `service` | `CatalogService` | Decide de dónde vienen las películas (API del grupo, TMDB o MySQL). |
| `repository` | `DBConnection`, `UserRepository`, `MovieRepository`, `GenreRepository`, `CinemaRepository`, `ShowtimeRepository`, `PurchaseRepository` | CRUD con JDBC y `PreparedStatement`. |
| `api` | `CinemexApiClient`, `TmdbClient`, `HttpHelper`, `ApiException` | Peticiones HTTP y conversión de JSON a objetos del modelo. |
| `util` | `AppConfig`, `PasswordUtils`, `Navigator`, `Alerts`, `BackgroundTask` | Configuración, hash de contraseñas, cambio de pantallas, mensajes y tareas en segundo plano. |

### Cambios de arquitectura
- **Fuente del catálogo:** las secciones Populares, En cartelera, Próximamente y el detalle se piden a la **API del grupo**. Como esa API no tiene búsqueda ni géneros, esos dos endpoints se piden **directo a TMDB** con la llave personal. Si la API del grupo no responde, la app usa TMDB directo como respaldo, como permite el documento de requisitos.
- **Diseño de la interfaz:** ícono original (`images/app-icon.png`) en lugar del logotipo de Cinemex, que es marca registrada.

## Herramientas usadas

| Herramienta | Para qué se usó |
|---|---|
| **VS Code** + Extension Pack for Java + Maven for Java | Escribir y ejecutar el código |
| **Maven** | Dependencias (JavaFX, MySQL Connector, Gson) y ejecución con `mvn clean javafx:run` |
| **Docker Desktop** | Contenedor `cinemex-mysql` con MySQL 8 (puerto 3308) |
| **DBeaver** | Conexión a la base del contenedor para revisar tablas y datos |
| **Gluon Scene Builder** | Editar visualmente las pantallas `.fxml` |
| **Git y GitHub** | Control de versiones con commits a lo largo del desarrollo |

### DBeaver conectado al contenedor de Docker
![DBeaver](docs/capturas/dbeaver.png)

### Pantalla de inicio de sesión abierta en Scene Builder
![Scene Builder](docs/capturas/scene-builder.png)

---

## Atribución

<img src="src/main/resources/images/tmdb-logo.png" alt="TMDB" width="200"/>

**This product uses the TMDB API but is not endorsed or certified by TMDB.**

El ícono de la app (`images/app-icon.png`) es un diseño original del proyecto; no es el logotipo de Cinemex.

Los datos de películas provienen de [The Movie Database (TMDB)](https://www.themoviedb.org/), a través de la API de películas del grupo. Este proyecto es académico y no está afiliado a Cinemex.
