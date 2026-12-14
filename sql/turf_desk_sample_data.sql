-- =====================================================================
-- Turf & Co-Working Desk Reservation System
-- Complete MySQL 8.x schema + sample data
--
-- Demo password for every seeded account: password123
--   admin@example.com  -> ADMIN  (venue/slot management)
--   owner@example.com  -> OWNER  (owns the two sample venues)
--   user@example.com   -> USER   (books slots)
--
-- This script is safe to re-run: it only creates missing tables and
-- ignores rows that already exist. For a clean reset, uncomment the
-- DROP block below before running it.
-- =====================================================================

CREATE DATABASE IF NOT EXISTS turf_desk_db
    CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE turf_desk_db;

-- WARNING: uncomment to wipe all data before reseeding
-- DROP TABLE IF EXISTS bookings;
-- DROP TABLE IF EXISTS time_slots;
-- DROP TABLE IF EXISTS venues;
-- DROP TABLE IF EXISTS users;

CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'USER',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_users_email UNIQUE (email),
    CONSTRAINT chk_users_role CHECK (role IN ('USER', 'OWNER', 'ADMIN'))
);

CREATE TABLE IF NOT EXISTS venues (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    owner_id BIGINT NOT NULL,
    name VARCHAR(150) NOT NULL,
    type VARCHAR(30) NOT NULL,
    address VARCHAR(255) NOT NULL,
    city VARCHAR(100) NOT NULL,
    hourly_rate DECIMAL(10, 2) NOT NULL,
    description TEXT,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_venues_owner FOREIGN KEY (owner_id) REFERENCES users(id),
    CONSTRAINT chk_venues_type CHECK (type IN ('TURF', 'COWORKING_DESK'))
);

CREATE TABLE IF NOT EXISTS time_slots (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    venue_id BIGINT NOT NULL,
    slot_date DATE NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    price DECIMAL(10, 2) NOT NULL,
    CONSTRAINT fk_slots_venue FOREIGN KEY (venue_id) REFERENCES venues(id) ON DELETE CASCADE,
    CONSTRAINT uq_venue_date_start UNIQUE (venue_id, slot_date, start_time)
);

CREATE TABLE IF NOT EXISTS bookings (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    slot_id BIGINT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'CONFIRMED',
    -- Generated column: 1 when CONFIRMED, NULL when CANCELLED.
    -- MySQL allows multiple NULLs in a UNIQUE index, but only one (slot_id, 1),
    -- so the database itself prevents double-booking.
    active_lock TINYINT AS (IF(status = 'CONFIRMED', 1, NULL)) STORED,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    cancelled_at TIMESTAMP NULL,
    CONSTRAINT fk_bookings_user FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT fk_bookings_slot FOREIGN KEY (slot_id) REFERENCES time_slots(id),
    CONSTRAINT chk_bookings_status CHECK (status IN ('CONFIRMED', 'CANCELLED')),
    CONSTRAINT uq_active_slot_booking UNIQUE (slot_id, active_lock)
);

-- ---------------------------------------------------------------------
-- Sample users (BCrypt hashes of "password123")
-- ---------------------------------------------------------------------
INSERT IGNORE INTO users (id, name, email, password_hash, role) VALUES
    (1, 'Site Admin', 'admin@example.com',
     '$2a$10$fzOUdlAfFDNP57u0dpWFleY/MHUzYCf/Y3.eBuiTqzlbR1CF03n9W', 'ADMIN'),
    (2, 'Alex Owner', 'owner@example.com',
     '$2a$10$xwMYVuSnoULzQNmP2mul9.L.NHkYBqyE3VUMGpxWjPuQpa9JIEqJi', 'OWNER'),
    (3, 'Sam Player', 'user@example.com',
     '$2a$10$AtsICwdIXA2TH63NhsStxeUIdqDZg.mnNz0kFqb7WaMScCbQajBqi', 'USER');

-- ---------------------------------------------------------------------
-- Sample venues
-- ---------------------------------------------------------------------
INSERT IGNORE INTO venues (id, owner_id, name, type, address, city, hourly_rate, description) VALUES
    (1, 2, 'GreenField 5-a-Side Turf', 'TURF',
     '42 Sports Complex Road, Baner', 'Pune', 1200.00,
     'FIFA-grade artificial grass with floodlights and drinking water.'),
    (2, 2, 'QuietBean Study & Co-Work Desk', 'COWORKING_DESK',
     '18 MG Road, Indiranagar', 'Bengaluru', 250.00,
     'High-speed fiber Wi-Fi, power outlets at every desk, and complimentary coffee.');

-- ---------------------------------------------------------------------
-- Hourly slots for today and tomorrow, 08:00-20:00 (12 slots per day)
-- ---------------------------------------------------------------------
INSERT IGNORE INTO time_slots (venue_id, slot_date, start_time, end_time, price)
SELECT v.id,
       d.slot_date,
       SEC_TO_TIME(h.hour * 3600),
       SEC_TO_TIME((h.hour + 1) * 3600),
       v.hourly_rate
FROM venues v
JOIN (
    SELECT CURDATE() AS slot_date
    UNION ALL SELECT CURDATE() + INTERVAL 1 DAY
) d
JOIN (
    SELECT 8 AS hour
    UNION ALL SELECT 9  UNION ALL SELECT 10 UNION ALL SELECT 11
    UNION ALL SELECT 12 UNION ALL SELECT 13 UNION ALL SELECT 14
    UNION ALL SELECT 15 UNION ALL SELECT 16 UNION ALL SELECT 17
    UNION ALL SELECT 18 UNION ALL SELECT 19
) h
WHERE v.id IN (1, 2);

-- ---------------------------------------------------------------------
-- One confirmed booking (tomorrow 10:00 at the turf)
-- ---------------------------------------------------------------------
INSERT IGNORE INTO bookings (id, user_id, slot_id, status, created_at)
SELECT 1, 3, ts.id, 'CONFIRMED', NOW()
FROM time_slots ts
WHERE ts.venue_id = 1
  AND ts.slot_date = CURDATE() + INTERVAL 1 DAY
  AND ts.start_time = '10:00:00'
LIMIT 1;

-- ---------------------------------------------------------------------
-- Verification
-- ---------------------------------------------------------------------
SELECT 'users' AS table_name, COUNT(*) AS row_count FROM users
UNION ALL SELECT 'venues', COUNT(*) FROM venues
UNION ALL SELECT 'time_slots', COUNT(*) FROM time_slots
UNION ALL SELECT 'bookings', COUNT(*) FROM bookings;
