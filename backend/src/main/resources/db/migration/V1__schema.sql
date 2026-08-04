CREATE TABLE stations (
    id              BIGSERIAL PRIMARY KEY,
    code            VARCHAR(10)  NOT NULL UNIQUE,
    name            VARCHAR(100) NOT NULL,
    sequence_order  INT          NOT NULL UNIQUE,
    distance_km     DOUBLE PRECISION NOT NULL
);

CREATE TABLE coaches (
    id            BIGSERIAL PRIMARY KEY,
    coach_number  INT          NOT NULL UNIQUE,
    type          VARCHAR(20)  NOT NULL,
    seat_count    INT          NOT NULL
);

CREATE TABLE seats (
    id          BIGSERIAL PRIMARY KEY,
    coach_id    BIGINT NOT NULL REFERENCES coaches(id),
    seat_number INT    NOT NULL,
    UNIQUE (coach_id, seat_number)
);

CREATE TABLE bookings (
    id                BIGSERIAL PRIMARY KEY,
    seat_id           BIGINT NOT NULL REFERENCES seats(id),
    from_station_id   BIGINT NOT NULL REFERENCES stations(id),
    to_station_id     BIGINT NOT NULL REFERENCES stations(id),
    passenger_name    VARCHAR(120) NOT NULL,
    passenger_email   VARCHAR(180) NOT NULL,
    fare              NUMERIC(10, 2) NOT NULL,
    status            VARCHAR(20) NOT NULL DEFAULT 'CONFIRMED',
    created_at        TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    version           BIGINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_bookings_seat ON bookings(seat_id);
CREATE INDEX idx_bookings_status ON bookings(status);
