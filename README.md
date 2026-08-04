# Segment-Based Train Seat Booking System

A segment-based reservation system for the Colombo Fort–Badulla line. Reserved seats in coaches 1–3 can be booked for individual legs of the journey, so the same physical seat can serve multiple passengers on non-overlapping segments.

## Quick start

Requirements: Docker and Docker Compose.

```bash
docker compose up --build
```

- **Frontend:** http://localhost:3000  
- **Backend API:** http://localhost:8080/api  

To stop: `docker compose down`

### Local development (without Docker)

**Database**

```bash
docker compose up db -d
```

**Backend**

```bash
cd backend
mvn spring-boot:run
```

**Frontend**

```bash
cd frontend
npm install
npm run dev
```

Open http://localhost:5173 — the Vite dev server proxies `/api` to the backend.

## Design decisions

### Segment occupancy model

Each booking stores a `from_station` and `to_station` (ordered by `sequence_order` along the route). A seat is occupied on the half-open interval `[from, to)` — from departure at the origin until arrival at the destination.

Two bookings on the same seat **overlap** when:

```
existing.from_order < requested.to_order AND existing.to_order > requested.from_order
```

Adjacent segments (e.g. Colombo→Kandy and Kandy→Badulla) do not overlap, so the same seat can be sold twice.

**Alternative considered:** storing per-segment rows (one row per inter-station leg). Rejected because it duplicates journey data and makes passenger/booking metadata harder to keep consistent. Interval bookings are simpler to query and match how passengers think about travel.

### Concurrency

Concurrent bookings on the same seat use **pessimistic row locking** (`SELECT … FOR UPDATE` on the seat row inside a transaction). After acquiring the lock, the service re-checks for overlapping confirmed bookings before insert.

**Alternative considered:** optimistic locking only. That works for low contention but can produce confusing retry loops under load. Pessimistic locking on the seat is a better fit for a booking hot path.

### Fare calculation

Fares are distance-based: `(destination.km − origin.km) × rate_per_km`, with a configurable reserved-coach multiplier. Values live in `application.yml` / environment variables so operations can tune pricing without redeploying logic.

Passengers pay only for the distance they travel — the main goal of segment booking.

### Configurability

Stations, coaches, and seats are stored in PostgreSQL and seeded via Flyway. Coach count, reserved vs unreserved split, and seats per coach can be changed in migration/seed data (or future admin tooling) without code changes.

Unreserved coaches (4–8) are modelled but excluded from segment booking — they remain first-come-first-served with no seat assignment.

## API overview

| Method | Path | Description |
|--------|------|-------------|
| GET | `/api/stations` | All stations in route order |
| GET | `/api/coaches` | Coach configuration |
| GET | `/api/seats/available?fromStationId=&toStationId=` | Seats free for the segment |
| GET | `/api/seats/map?fromStationId=&toStationId=` | Full seat map with availability |
| GET | `/api/fare/quote?fromStationId=&toStationId=` | Fare for a journey |
| POST | `/api/bookings` | Create a booking |
| GET | `/api/bookings/{id}` | Booking details |
| GET | `/api/admin/stats` | Occupancy and revenue summary |

## Extra credit features

### Seat map visualization
Interactive grid for coaches 1–3 showing available vs occupied seats for the selected segment, with tooltips for existing legs on partially booked seats.

### Admin operations view
Dashboard at `/admin` with total bookings, revenue, and per-coach occupancy bars.

### Conflict handling in the UI
Loading states during search and booking; API conflict responses (HTTP 409) surface as user-readable messages when a seat is taken between selection and confirmation.

## Environment variables

| Variable | Default | Purpose |
|----------|---------|---------|
| `DB_URL` | `jdbc:postgresql://localhost:5432/train_booking` | Database JDBC URL |
| `DB_USERNAME` | `booking_user` | Database user |
| `DB_PASSWORD` | `booking_pass` | Database password |
| `FARE_RATE_PER_KM` | `2.50` | Base fare rate (LKR) |
| `FARE_RESERVED_SURCHARGE` | `1.0` | Multiplier for reserved coaches |
| `CORS_ORIGINS` | `http://localhost:5173,…` | Allowed frontend origins |

## Tests

```bash
cd backend && mvn test
```

## Challenges

- **Overlap logic edge cases:** Ensuring adjacent segments (shared endpoint station) never conflict required careful use of strict inequalities on sequence order.
- **Lazy loading in transactions:** Booking responses fetch seat/coach inside the transactional read to avoid `LazyInitializationException`.

## License

MIT — submission project for LSF SE Interview 2026.
