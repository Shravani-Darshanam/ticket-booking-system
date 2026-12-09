# Ticket Booking System

A backend for booking event and movie tickets, built with **Spring Boot** and **MySQL**. Users browse events and shows, pick seats, hold them for a few minutes, pay (mock), and get a confirmed booking. The core engineering problem is making sure **two people can never book the same seat**, even when they click at the same moment.

> **Status:** in active development as a 20-day build with one feature committed per day. The [feature table](#features) and [roadmap](#roadmap) show what is done.

## Table of contents

- [Features](#features)
- [Tech stack](#tech-stack)
- [Architecture](#architecture)
- [Data model](#data-model)
- [Preventing double booking](#preventing-double-booking)
- [Booking flow](#booking-flow)
- [API reference](#api-reference)
- [Getting started](#getting-started)
- [Configuration](#configuration)
- [Testing](#testing)
- [Project structure](#project-structure)
- [Roadmap](#roadmap)
- [Deployment](#deployment)
- [Future improvements](#future-improvements)
- [Author](#author)

## Features

| Feature | Status |
|---|---|
| Event CRUD and bulk create | Done |
| MySQL persistence with Spring Data JPA | Done |
| Venues, seats, shows, and per-show seat status | Planned |
| DTOs, validation, and global exception handling | Planned |
| Event search by city, category, language, with pagination and sorting | Planned |
| User registration and login with JWT | Planned |
| Role-based access (`USER`, `ADMIN`) | Planned |
| Seat map per show | Planned |
| Seat hold with automatic expiry | Planned |
| Booking, mock payment, cancellation, and booking history | Planned |
| Double-booking prevention (optimistic and pessimistic locking) | Planned |
| Concurrency test and unit tests | Planned |
| Swagger / OpenAPI documentation | Planned |
| Deployment | Planned |

## Tech stack

| Layer | Technology |
|---|---|
| Language | Java 17 |
| Framework | Spring Boot (Web MVC, Data JPA, Validation, Security) |
| Database | MySQL |
| ORM | Hibernate via Spring Data JPA |
| Authentication | JWT with Spring Security |
| API docs | Swagger / OpenAPI |
| Testing | JUnit, Mockito |
| Build tool | Maven |

## Architecture

The application uses a layered structure:

```
Client (Postman / Swagger / frontend)
        |
   Controller layer   -> HTTP, request and response handling
        |
    Service layer     -> business rules, transactions
        |
  Repository layer    -> Spring Data JPA
        |
      MySQL
```

- **Controllers** only handle HTTP and delegate to services.
- **Services** hold the business logic, such as seat holds and booking rules, and run inside transactions.
- **Repositories** are Spring Data JPA interfaces.
- **DTOs** separate the API shape from the database entities.
- **A global exception handler** returns consistent JSON error responses.

## Data model

```mermaid
erDiagram
    USER ||--o{ BOOKING : makes
    EVENT ||--o{ SHOW : has
    VENUE ||--o{ SHOW : hosts
    VENUE ||--o{ SEAT : contains
    SHOW ||--o{ SHOW_SEAT : offers
    SEAT ||--o{ SHOW_SEAT : "status per show"
    BOOKING ||--o{ BOOKING_SEAT : includes
    SHOW_SEAT ||--o{ BOOKING_SEAT : "reserved by"
    SHOW ||--o{ BOOKING : "booked for"
    BOOKING ||--o| PAYMENT : "paid by"
```

| Entity | Key fields | Notes |
|---|---|---|
| `User` | name, email, password, role | Role is `USER` or `ADMIN`. Passwords are stored hashed (BCrypt). |
| `Event` | title, category, city, language | A movie, concert, or show |
| `Venue` | name, city, address | A theatre or hall |
| `Seat` | venue, row, number, type | A physical seat in a venue |
| `Show` | event, venue, start time, price | One screening or performance |
| `ShowSeat` | show, seat, status, version, hold expiry | Status per seat per show: `AVAILABLE`, `HELD`, `BOOKED` |
| `Booking` | user, show, status, total amount, created at | Status: `PENDING`, `CONFIRMED`, `CANCELLED`, `EXPIRED` |
| `BookingSeat` | booking, show seat | Links a booking to its seats |
| `Payment` | booking, amount, status, reference | Mock payment |

`ShowSeat` is separate from `Seat` because a physical seat is the same every day, but its availability is different for every show.

## Preventing double booking

When two users try to take the same seat at the same moment, only one must succeed.

**Optimistic locking (default)**
- `ShowSeat` has a `@Version` field.
- If two transactions update the same row, the second fails with an optimistic locking exception.
- The API catches it and returns `409 Conflict` ("Seat was just taken, please pick another").
- It is fast and works well when conflicts are rare.

**Pessimistic locking (option)**
- The repository query that loads seats uses `@Lock(LockModeType.PESSIMISTIC_WRITE)`.
- The database locks those rows until the transaction ends, so a second request waits.
- It is safer under heavy contention but slower.

**Seat holds with expiry**
- Selecting seats marks them `HELD` with an expiry time (for example, 5 minutes).
- A scheduled job releases expired holds back to `AVAILABLE` and marks the booking `EXPIRED`.

**Verification**
- A multi-threaded test fires many simultaneous booking requests for the same seat and asserts that exactly one succeeds.

## Booking flow

1. A user logs in and receives a JWT.
2. The user opens a show and views the seat map.
3. The user selects seats, and the API creates a `PENDING` booking and marks the seats `HELD`.
4. The user pays (mock). On success the booking becomes `CONFIRMED` and the seats become `BOOKED`.
5. If the user does not pay in time, the hold expires and the seats are released.
6. The user can cancel a booking, which releases its seats.

## API reference

Base URL: `http://localhost:8080`

Protected endpoints need the header `Authorization: Bearer <token>`.

### Auth

| Method | Endpoint | Access | Status |
|---|---|---|---|
| `POST` | `/api/auth/register` | Public | Planned |
| `POST` | `/api/auth/login` | Public | Planned |

### Events

| Method | Endpoint | Access | Status |
|---|---|---|---|
| `GET` | `/api/events` | Public | Done |
| `GET` | `/api/events?city=&category=&language=&page=&size=&sort=` | Public | Planned |
| `GET` | `/api/events/{id}` | Public | Done |
| `GET` | `/api/events/{id}/shows` | Public | Planned |
| `POST` | `/api/events` | Admin | Done |
| `POST` | `/api/events/bulk` | Admin | Done |
| `PUT` | `/api/events/{id}` | Admin | Done |
| `DELETE` | `/api/events/{id}` | Admin | Done |

Admin-only access is applied once security is added.

### Venues and shows

| Method | Endpoint | Access | Status |
|---|---|---|---|
| `POST` | `/api/venues` | Admin | Planned |
| `GET` | `/api/venues` | Public | Planned |
| `POST` | `/api/shows` | Admin | Planned |
| `GET` | `/api/shows/{id}` | Public | Planned |
| `GET` | `/api/shows/{id}/seats` | Public | Planned |
| `GET` | `/api/shows/{id}/bookings` | Admin | Planned |

### Bookings

| Method | Endpoint | Access | Status |
|---|---|---|---|
| `POST` | `/api/bookings` | User | Planned |
| `POST` | `/api/bookings/{id}/pay` | User | Planned |
| `DELETE` | `/api/bookings/{id}` | User | Planned |
| `GET` | `/api/bookings/my` | User | Planned |
| `GET` | `/api/bookings/{id}` | User | Planned |

### Example: create an event

```http
POST /api/events
Content-Type: application/json

{
  "title": "Leo",
  "category": "MOVIE",
  "city": "Hyderabad",
  "language": "Telugu"
}
```

Response `201 Created`:

```json
{
  "id": 1,
  "title": "Leo",
  "category": "MOVIE",
  "city": "Hyderabad",
  "language": "Telugu"
}
```

### Example: create several events at once

```http
POST /api/events/bulk
Content-Type: application/json

[
  {"title": "Coldplay Live", "category": "CONCERT", "city": "Mumbai", "language": "English"},
  {"title": "Pushpa 2", "category": "MOVIE", "city": "Hyderabad", "language": "Telugu"}
]
```

### Example: booking a seat that was just taken (planned)

```json
{
  "timestamp": "2026-12-20T10:15:30Z",
  "status": 409,
  "error": "Conflict",
  "message": "One or more selected seats are no longer available",
  "path": "/api/bookings"
}
```

Interactive API docs will be available at `/swagger-ui.html` once Swagger is added.

## Getting started

### Prerequisites

- Java 17
- MySQL 8 or later, running locally
- Maven (or the included `mvnw` wrapper)

### 1. Clone the repository

```bash
git clone https://github.com/Shravani-Darshanam/ticket-booking-system.git
cd ticket-booking-system
```

### 2. Create the database

```sql
CREATE DATABASE ticketbooking;
```

Tables are created automatically by Hibernate on first run.

### 3. Set the database password

The password is read from an environment variable, so it is never stored in the repository.

**Windows (PowerShell)**

```powershell
$env:DB_PASSWORD="your_mysql_password"
```

**macOS / Linux**

```bash
export DB_PASSWORD=your_mysql_password
```

In IntelliJ, set it under **Run > Edit Configurations > Environment variables**.

### 4. Run the application

```bash
./mvnw spring-boot:run
```

On Windows, use `.\mvnw.cmd spring-boot:run`. The API starts at `http://localhost:8080`.

### 5. Try it

```bash
curl http://localhost:8080/api/events
```

## Configuration

| Variable | Purpose | Default |
|---|---|---|
| `DB_PASSWORD` | MySQL password | none, must be set |
| `DB_URL` | JDBC URL (planned, for deployment) | `jdbc:mysql://localhost:3306/ticketbooking` |
| `DB_USERNAME` | MySQL user (planned, for deployment) | `root` |
| `JWT_SECRET` | Key used to sign tokens (planned) | none, must be set |

Other settings live in `src/main/resources/application.properties`.

## Testing

```bash
./mvnw test
```

Planned tests:

- **Unit tests** for the booking service using JUnit and Mockito
- **Concurrency test** where multiple threads book the same seat and exactly one succeeds
- **Hold expiry test** checking that expired holds release their seats

## Project structure

```
src/main/java/com/shravani/ticketbooking
├── controller    # REST endpoints
├── dto           # Request and response objects
├── exception     # Custom exceptions and global handler
├── model         # JPA entities
├── repository    # Spring Data JPA repositories
├── security      # JWT and Spring Security configuration
├── service       # Business logic
└── TicketbookingApplication.java
```

Some packages appear only as the features that need them are built.

## Roadmap

- [x] Day 1: Project setup, `Event` listing endpoint
- [x] Day 2: Event CRUD endpoints
- [x] Day 3: JPA and MySQL persistence
- [ ] Day 4: Venue and seat entities
- [ ] Day 5: Shows and per-show seat status
- [ ] Day 6: DTOs and layered structure
- [ ] Day 7: Validation and global exception handling
- [ ] Day 8: Event search with pagination
- [ ] Day 9: User registration with encoded passwords
- [ ] Day 10: JWT login
- [ ] Day 11: Role-based access
- [ ] Day 12: Seat map endpoint
- [ ] Day 13: Booking with seat hold
- [ ] Day 14: Mock payment and booking confirmation
- [ ] Day 15: Optimistic locking
- [ ] Day 16: Pessimistic locking option
- [ ] Day 17: Hold expiry job and cancellation
- [ ] Day 18: Concurrency test
- [ ] Day 19: Unit tests and Swagger docs
- [ ] Day 20: Final README and deployment

## Deployment

**Live demo:** _coming soon_

Deployment steps will be added after the build is complete.

## Future improvements

- Redis caching for event and seat-map reads
- A real payment gateway instead of the mock payment
- Email notifications for bookings and holds about to expire
- Rate limiting on booking endpoints
- A web frontend

## Author

**Shravani Darshanam**

- GitHub: [Shravani-Darshanam](https://github.com/Shravani-Darshanam)
- LinkedIn: [shravani-darshanam](https://www.linkedin.com/in/shravani-darshanam-071875260/)
