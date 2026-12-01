# Diagrama de clases actualizado (Entrega 2)

Es el diagrama de la Entrega 1 con los nombres en inglés. Lo que cambió está marcado
con `«nuevo»` y se explica en el README, en la sección **Cambios respecto al diseño**.
GitHub dibuja este diagrama automáticamente.

| Entrega 1 (español) | Entrega 2 (código) |
|---|---|
| Cartelera | `Billboard` |
| Pelicula | `Movie` |
| Funcion | `Showtime` |
| Cine | `Cinema` |
| Sala | `Room` |
| Asiento | `Seat` |
| Boleto | `Ticket` (ahora abstracta) |
| Compra | `Purchase` |
| Pago | `Payment` |
| Usuario | `User` |
| Cuenta | `Account` |
| ServicioAutenticacion | `AuthenticationService` |

```mermaid
classDiagram
    direction LR

    class Billboard {
        -List~Movie~ movies
        -int page «nuevo»
        -int totalPages «nuevo»
        +listMovies() List~Movie~
        +searchMovie(title String) Movie
    }

    class Movie {
        -int idMovie
        -int tmdbId «nuevo»
        -String title
        -String synopsis
        -int duration
        -String rating
        -String posterUrl «nuevo»
        -String releaseDate «nuevo»
        -List~String~ genres «nuevo»
        +getInformation() String
    }

    class Genre {
        «nuevo»
        -int idGenre
        -String name
    }

    class Showtime {
        -int idShowtime
        -LocalDate date
        -LocalTime time
        -String language
        -String format
        -Movie movie
        -Room room
        +getAvailableSeats() List~Seat~
        +validateAvailability(seats List~Seat~) boolean
    }

    class Cinema {
        -int idCinema
        -String name
        -String address
        +getRooms() List~Room~
    }

    class Room {
        -int idRoom
        -int number
        +getSeats() List~Seat~
    }

    class Seat {
        -int idSeat
        -String row
        -int number
        -String type
    }

    class Ticket {
        <<abstract>>
        -int idTicket
        -String type
        -double price
        -Seat seat
        +getBasePrice()* double
    }
    class AdultTicket {
        «nuevo»
        +getBasePrice() double
    }
    class ChildTicket {
        «nuevo»
        +getBasePrice() double
    }
    class SeniorTicket {
        «nuevo»
        +getBasePrice() double
    }

    class Purchase {
        -int idPurchase
        -LocalDate date
        -double total
        -String status
        -User user
        -Showtime showtime
        -List~Ticket~ tickets
        -Payment payment
        +Purchase(user User, showtime Showtime)
        +addTicket(ticket Ticket) void
        +calculateTotal() double
        +confirm() void
        +reject() void
    }

    class Payment {
        -int idPayment
        -String method
        -double amount
        -String status
        +simulatePayment(method String, amount double) boolean
        +simulatePayment(method String, amount double, data String) boolean «nuevo»
    }

    class User {
        -int idUser
        -String firstNames
        -String lastNames
        -String phone
        -LocalDate birthDate
        -Role role «nuevo»
        +getData() String
    }

    class Role {
        <<enumeration>>
        CUSTOMER
        ADMIN
    }

    class Account {
        -String email
        -String passwordHash
        -String salt «nuevo»
        -boolean active
        +validateCredentials(email String, password String) boolean
        +updateCredentials(newPassword String) void
    }

    class AuthenticationService {
        +registerUser(user User, account Account) boolean
        +login(email String, password String) boolean
        +verifySession() boolean
        +logout() void
    }

    Billboard ..> Movie : consulta
    Movie "1" -- "0..*" Showtime
    Movie "0..*" -- "0..*" Genre
    Cinema "1" *-- "1..*" Room
    Room "1" *-- "1..*" Seat
    Showtime "0..*" -- "1" Room
    Purchase "0..*" -- "1" Showtime
    Purchase "1" *-- "1..*" Ticket
    Ticket "0..*" -- "1" Seat
    Purchase "1" -- "0..1" Payment
    User "1" -- "0..*" Purchase
    User "1" -- "1" Account
    User --> Role
    Ticket <|-- AdultTicket
    Ticket <|-- ChildTicket
    Ticket <|-- SeniorTicket
    AuthenticationService ..> User : registra
    AuthenticationService ..> Account : valida
```

## Arquitectura (MVC)

```mermaid
flowchart LR
    V["Vistas FXML<br/>(Scene Builder)"] --> C["controllers<br/>(LoginController, BillboardController...)"]
    C --> S["service<br/>(AuthenticationService, PurchaseService, CatalogService)"]
    S --> M["model<br/>(clases del UML)"]
    S --> R["repository<br/>(JDBC + PreparedStatement)"]
    S --> A["api<br/>(HttpClient + Gson)"]
    R --> DB[("MySQL en Docker")]
    A --> API["API de compañeros"]
    A --> TMDB["TMDB"]
```
