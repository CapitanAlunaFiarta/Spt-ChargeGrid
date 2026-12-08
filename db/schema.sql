-- ChargeGrid: structura de referință a celor 3 scheme (secțiunea 4 din raportul tehnic).
-- La rulare, tabelele sunt create de Hibernate din entitățile JPA (ddl-auto=update);
-- scriptul servește la import în MySQL Workbench și la verificarea modelului.

-- ============ identity_db (identity-service) ============
CREATE DATABASE IF NOT EXISTS identity_db;
USE identity_db;

CREATE TABLE users (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    email         VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    first_name    VARCHAR(50)  NOT NULL,
    last_name     VARCHAR(50)  NOT NULL,
    phone         VARCHAR(20),
    enabled       BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at    DATETIME(6)  NOT NULL
);

CREATE TABLE roles (
    id   INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(30) NOT NULL UNIQUE -- ROLE_DRIVER, ROLE_OPERATOR, ROLE_ADMIN
);

CREATE TABLE user_roles (
    user_id BIGINT NOT NULL,
    role_id INT    NOT NULL,
    PRIMARY KEY (user_id, role_id),
    FOREIGN KEY (user_id) REFERENCES users (id),
    FOREIGN KEY (role_id) REFERENCES roles (id)
);

-- ============ station_db (station-service) ============
CREATE DATABASE IF NOT EXISTS station_db;
USE station_db;

CREATE TABLE charging_stations (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    name             VARCHAR(100) NOT NULL,
    address          VARCHAR(200) NOT NULL,
    city             VARCHAR(60)  NOT NULL,
    latitude         DECIMAL(9, 6),
    longitude        DECIMAL(9, 6),
    operator_user_id BIGINT,               -- referință logică la identity_db.users.id
    active           BOOLEAN      NOT NULL DEFAULT TRUE,
    INDEX idx_station_city (city)
);

CREATE TABLE tariffs (
    id               INT AUTO_INCREMENT PRIMARY KEY,
    name             VARCHAR(50)   NOT NULL UNIQUE,
    price_per_kwh    DECIMAL(8, 4) NOT NULL,
    idle_fee_per_min DECIMAL(8, 4) NOT NULL DEFAULT 0,
    currency         CHAR(3)       NOT NULL DEFAULT 'RON'
);

CREATE TABLE connectors (
    id                BIGINT AUTO_INCREMENT PRIMARY KEY,
    station_id        BIGINT        NOT NULL,
    tariff_id         INT           NOT NULL,
    connector_type    VARCHAR(20)   NOT NULL, -- TYPE2, CCS2, CHADEMO
    max_power_kw      DECIMAL(6, 2) NOT NULL,
    status            VARCHAR(20)   NOT NULL, -- AVAILABLE, RESERVED, CHARGING, OUT_OF_SERVICE
    status_updated_at DATETIME(6),
    FOREIGN KEY (station_id) REFERENCES charging_stations (id) ON DELETE CASCADE,
    FOREIGN KEY (tariff_id) REFERENCES tariffs (id)
);

-- ============ booking_db (booking-service) ============
CREATE DATABASE IF NOT EXISTS booking_db;
USE booking_db;

CREATE TABLE vehicles (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id        BIGINT      NOT NULL,   -- referință logică la identity_db.users.id
    plate_number   VARCHAR(15) NOT NULL UNIQUE,
    brand          VARCHAR(40),
    model          VARCHAR(40),
    battery_kwh    DECIMAL(6, 2),
    connector_type VARCHAR(20) NOT NULL
);

CREATE TABLE reservations (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id      BIGINT      NOT NULL,     -- referință logică la identity_db.users.id
    connector_id BIGINT      NOT NULL,     -- referință logică la station_db.connectors.id
    vehicle_id   BIGINT      NOT NULL,
    start_time   DATETIME(6) NOT NULL,
    end_time     DATETIME(6) NOT NULL,
    status       VARCHAR(20) NOT NULL,     -- PENDING, CONFIRMED, CANCELLED, COMPLETED, EXPIRED
    created_at   DATETIME(6) NOT NULL,
    FOREIGN KEY (vehicle_id) REFERENCES vehicles (id),
    CHECK (end_time > start_time),
    INDEX idx_reservation_slot (connector_id, start_time, end_time)
);

CREATE TABLE charging_sessions (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    reservation_id BIGINT UNIQUE,          -- NULL = sesiune fără rezervare
    user_id        BIGINT        NOT NULL,
    connector_id   BIGINT        NOT NULL,
    vehicle_id     BIGINT        NOT NULL,
    started_at     DATETIME(6)   NOT NULL,
    ended_at       DATETIME(6),
    energy_kwh     DECIMAL(8, 3) NOT NULL DEFAULT 0,
    status         VARCHAR(20)   NOT NULL, -- ACTIVE, COMPLETED, FAILED
    FOREIGN KEY (reservation_id) REFERENCES reservations (id),
    FOREIGN KEY (vehicle_id) REFERENCES vehicles (id)
);

CREATE TABLE invoices (
    id                    BIGINT AUTO_INCREMENT PRIMARY KEY,
    session_id            BIGINT         NOT NULL UNIQUE,
    user_id               BIGINT         NOT NULL,
    price_per_kwh_applied DECIMAL(8, 4)  NOT NULL,
    total_amount          DECIMAL(10, 2) NOT NULL,
    currency              CHAR(3)        NOT NULL,
    payment_status        VARCHAR(10)    NOT NULL, -- UNPAID, PAID
    issued_at             DATETIME(6)    NOT NULL,
    FOREIGN KEY (session_id) REFERENCES charging_sessions (id)
);
