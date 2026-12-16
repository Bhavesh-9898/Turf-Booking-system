-- =====================================================================
-- Turf Reservation System
-- Complete MySQL 8.x schema + sample data (25 venues across Maharashtra)
--
-- Demo password for every seeded account: password123
--   admin@example.com        -> ADMIN  (venue/slot management)
--   owner@example.com        -> OWNER  (demo owner; owns GreenField 5-a-Side Turf)
--   owner2@example.com ... owner25@example.com -> OWNER (additional sample owners)
--   user@example.com         -> USER   (books slots)
--
-- This script is safe to re-run: it only creates missing tables and
-- ignores rows that already exist. For a clean reset, uncomment the
-- DROP block below before running it.
-- =====================================================================

CREATE DATABASE IF NOT EXISTS turf_desk_db
    CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE turf_desk_db;

-- WARNING: uncomment to wipe all data before reseeding
-- DROP TABLE IF EXISTS notifications;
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
    CONSTRAINT chk_venues_type CHECK (type IN ('TURF'))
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

CREATE TABLE IF NOT EXISTS notifications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    message VARCHAR(500) NOT NULL,
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    related_booking_id BIGINT NULL,
    CONSTRAINT fk_notifications_user FOREIGN KEY (user_id) REFERENCES users(id)
);

-- ---------------------------------------------------------------------
-- Sample users (BCrypt hashes of "password123")
-- $2a$10$AtsICwdIXA2TH63NhsStxeUIdqDZg.mnNz0kFqb7WaMScCbQajBqi
-- ---------------------------------------------------------------------
INSERT IGNORE INTO users (id, name, email, password_hash, role) VALUES
    (1,  'Site Admin',           'admin@example.com',       '$2a$10$fzOUdlAfFDNP57u0dpWFleY/MHUzYCf/Y3.eBuiTqzlbR1CF03n9W', 'ADMIN'),
    (2,  'Alex Owner',           'owner@example.com',       '$2a$10$AtsICwdIXA2TH63NhsStxeUIdqDZg.mnNz0kFqb7WaMScCbQajBqi', 'OWNER'),
    (3,  'Priya Patel',          'owner2@example.com',      '$2a$10$AtsICwdIXA2TH63NhsStxeUIdqDZg.mnNz0kFqb7WaMScCbQajBqi', 'OWNER'),
    (4,  'Amit Deshmukh',        'owner3@example.com',      '$2a$10$AtsICwdIXA2TH63NhsStxeUIdqDZg.mnNz0kFqb7WaMScCbQajBqi', 'OWNER'),
    (5,  'Sneha Joshi',          'owner4@example.com',      '$2a$10$AtsICwdIXA2TH63NhsStxeUIdqDZg.mnNz0kFqb7WaMScCbQajBqi', 'OWNER'),
    (6,  'Vikram Singh',         'owner5@example.com',      '$2a$10$AtsICwdIXA2TH63NhsStxeUIdqDZg.mnNz0kFqb7WaMScCbQajBqi', 'OWNER'),
    (7,  'Anjali Reddy',         'owner6@example.com',      '$2a$10$AtsICwdIXA2TH63NhsStxeUIdqDZg.mnNz0kFqb7WaMScCbQajBqi', 'OWNER'),
    (8,  'Rohan Kulkarni',       'owner7@example.com',      '$2a$10$AtsICwdIXA2TH63NhsStxeUIdqDZg.mnNz0kFqb7WaMScCbQajBqi', 'OWNER'),
    (9,  'Kavita More',          'owner8@example.com',      '$2a$10$AtsICwdIXA2TH63NhsStxeUIdqDZg.mnNz0kFqb7WaMScCbQajBqi', 'OWNER'),
    (10, 'Suresh Patil',         'owner9@example.com',      '$2a$10$AtsICwdIXA2TH63NhsStxeUIdqDZg.mnNz0kFqb7WaMScCbQajBqi', 'OWNER'),
    (11, 'Meera Nair',           'owner10@example.com',     '$2a$10$AtsICwdIXA2TH63NhsStxeUIdqDZg.mnNz0kFqb7WaMScCbQajBqi', 'OWNER'),
    (12, 'Arjun Pawar',          'owner11@example.com',     '$2a$10$AtsICwdIXA2TH63NhsStxeUIdqDZg.mnNz0kFqb7WaMScCbQajBqi', 'OWNER'),
    (13, 'Divya Shah',           'owner12@example.com',     '$2a$10$AtsICwdIXA2TH63NhsStxeUIdqDZg.mnNz0kFqb7WaMScCbQajBqi', 'OWNER'),
    (14, 'Nikhil Gowda',         'owner13@example.com',     '$2a$10$AtsICwdIXA2TH63NhsStxeUIdqDZg.mnNz0kFqb7WaMScCbQajBqi', 'OWNER'),
    (15, 'Pooja Bhosale',        'owner14@example.com',     '$2a$10$AtsICwdIXA2TH63NhsStxeUIdqDZg.mnNz0kFqb7WaMScCbQajBqi', 'OWNER'),
    (16, 'Kiran Jadhav',         'owner15@example.com',     '$2a$10$AtsICwdIXA2TH63NhsStxeUIdqDZg.mnNz0kFqb7WaMScCbQajBqi', 'OWNER'),
    (17, 'Rajesh Yadav',         'owner16@example.com',     '$2a$10$AtsICwdIXA2TH63NhsStxeUIdqDZg.mnNz0kFqb7WaMScCbQajBqi', 'OWNER'),
    (18, 'Swati Chavan',         'owner17@example.com',     '$2a$10$AtsICwdIXA2TH63NhsStxeUIdqDZg.mnNz0kFqb7WaMScCbQajBqi', 'OWNER'),
    (19, 'Manoj Sawant',         'owner18@example.com',     '$2a$10$AtsICwdIXA2TH63NhsStxeUIdqDZg.mnNz0kFqb7WaMScCbQajBqi', 'OWNER'),
    (20, 'Neha Desai',           'owner19@example.com',     '$2a$10$AtsICwdIXA2TH63NhsStxeUIdqDZg.mnNz0kFqb7WaMScCbQajBqi', 'OWNER'),
    (21, 'Sachin Ghosh',         'owner20@example.com',     '$2a$10$AtsICwdIXA2TH63NhsStxeUIdqDZg.mnNz0kFqb7WaMScCbQajBqi', 'OWNER'),
    (22, 'Rashmi Iyer',          'owner21@example.com',     '$2a$10$AtsICwdIXA2TH63NhsStxeUIdqDZg.mnNz0kFqb7WaMScCbQajBqi', 'OWNER'),
    (23, 'Deepak Malhotra',      'owner22@example.com',     '$2a$10$AtsICwdIXA2TH63NhsStxeUIdqDZg.mnNz0kFqb7WaMScCbQajBqi', 'OWNER'),
    (24, 'Sunita Kapoor',        'owner23@example.com',     '$2a$10$AtsICwdIXA2TH63NhsStxeUIdqDZg.mnNz0kFqb7WaMScCbQajBqi', 'OWNER'),
    (25, 'Ashok Verma',          'owner24@example.com',     '$2a$10$AtsICwdIXA2TH63NhsStxeUIdqDZg.mnNz0kFqb7WaMScCbQajBqi', 'OWNER'),
    (26, 'Geeta Menon',          'owner25@example.com',     '$2a$10$AtsICwdIXA2TH63NhsStxeUIdqDZg.mnNz0kFqb7WaMScCbQajBqi', 'OWNER'),
    (27, 'Sam Player',           'user@example.com',        '$2a$10$AtsICwdIXA2TH63NhsStxeUIdqDZg.mnNz0kFqb7WaMScCbQajBqi', 'USER');

-- ---------------------------------------------------------------------
-- Sample venues (25 turfs across Maharashtra, 1 per owner)
-- ---------------------------------------------------------------------
INSERT IGNORE INTO venues (id, owner_id, name, type, address, city, hourly_rate, description) VALUES
    (1,  2,  'GreenField 5-a-Side Turf',      'TURF', '42 Sports Complex Road, Baner',                      'Pune',       1200.00, 'FIFA-grade artificial grass with floodlights and drinking water.'),
    (2,  3,  'Elite Football Arena',           'TURF', '15 FC Road, Deccan Gymkhana',                        'Pune',       1100.00, 'Professional 5v5 turf with synthetic grass and evening lighting.'),
    (3,  4,  'Champions Turf Club',            'TURF', '88 JM Road, Shivajinagar',                           'Pune',       1300.00, 'Premium turf with changing rooms and refreshment area.'),
    (4,  5,  'Striker Sports Ground',          'TURF', '210 Wakad Road, near Euro School',                   'Pune',       1000.00, 'Well-maintained 7v7 turf with parking facility.'),
    (5,  6,  'GoalZone Football Turf',         'TURF', '55 Hinjewadi Phase 1, IT Park',                      'Pune',       1150.00, 'Corporate-friendly turf with floodlights and WiFi.'),
    (6,  7,  'Nashik Premier Turf',            'TURF', '12 College Road, near BYK College',                  'Nashik',     900.00,  'Spacious 5-a-side turf with synthetic grass.'),
    (7,  8,  'Nashik Striker Arena',           'TURF', '33 Gangapur Road, near City Mall',                   'Nashik',     950.00, 'Modern turf with LED floodlights and seating area.'),
    (8,  9,  'Nashik Champions Ground',        'TURF', '77 Mumbai Agra Highway, Satpur',                       'Nashik',     850.00, 'Large 7v7 turf with ample parking.'),
    (9,  10, 'Aurangabad Football Park',       'TURF', '25 Jalna Road, near MIT College',                      'Aurangabad', 800.00, 'Quality artificial turf with floodlights.'),
    (10, 11, 'Aurangabad Elite Turf',          'TURF', '18 Beed Bypass, near CIDCO',                         'Aurangabad', 850.00, 'Well-lit 5v5 turf with changing rooms.'),
    (11, 12, 'Kolhapur Sports Turf',           'TURF', '45 Tarabai Park, near Railway Station',              'Kolhapur',   900.00, 'Popular local turf with synthetic surface.'),
    (12, 13, 'Kolhapur Striker Zone',          'TURF', '67 Rajarampuri, 13th Lane',                          'Kolhapur',   950.00, 'Floodlit turf with refreshment counter.'),
    (13, 14, 'Solapur Football Ground',        'TURF', '10 Vijapur Road, near Solapur University',             'Solapur',    800.00, 'Spacious 7-a-side turf with parking.'),
    (14, 15, 'Solapur Champions Arena',        'TURF', '22 Hotgi Road, near MIDC',                           'Solapur',    850.00, 'Well-maintained synthetic grass turf.'),
    (15, 16, 'Amravati Premier Turf',          'TURF', '55 Camp Road, near District Court',                  'Amravati',   750.00, 'Affordable 5v5 turf with evening lights.'),
    (16, 17, 'Amravati Elite Football',        'TURF', '33 Badnera Road, near Hotel Ramdaspeth',               'Amravati',   780.00, 'Modern turf with synthetic grass and floodlights.'),
    (17, 18, 'Nagpur Striker Turf',            'TURF', '10 Wardha Road, near Ravi Nagar',                    'Nagpur',     1100.00, 'Premium turf with international standard grass.'),
    (18, 19, 'Nagpur Champions Ground',        'TURF', '44 Medical Square, near AIIMS',                      'Nagpur',     1150.00, 'Top-tier 7v7 turf with professional facilities.'),
    (19, 20, 'Nagpur Football Arena',          'TURF', '77 Sitabuldi, near Zero Mile',                       'Nagpur',     1200.00, 'Central location with premium synthetic turf.'),
    (20, 21, 'Thane Green Turf',               'TURF', '15 Ghodbunder Road, near HyperCity',                 'Thane',      1000.00, 'Well-lit turf with synthetic grass.'),
    (21, 22, 'Thane Football Park',            'TURF', '33 Majiwada, near Viviana Mall',                     'Thane',      1050.00, 'Convenient location with floodlights.'),
    (22, 23, 'Navi Mumbai Striker Turf',       'TURF', '22 Palm Beach Road, Sector 17, Vashi',               'Navi Mumbai',1200.00, 'Beach-side premium 5v5 turf.'),
    (23, 24, 'Navi Mumbai Champions',          'TURF', '44 Sector 11, near CIDCO Exhibition',                'Navi Mumbai',1150.00, 'Large 7-a-side turf with parking.'),
    (24, 25, 'Mumbai Bandra Football',         'TURF', '10 Carter Road, near Bandra Bandstand',              'Mumbai',     1500.00, 'Iconic Bandra location with premium turf.'),
    (25, 26, 'Mumbai Andheri Sports',          'TURF', '55 SV Road, near Infinity Mall, Andheri West',       'Mumbai',     1400.00, 'Popular suburban turf with floodlights.');

-- ---------------------------------------------------------------------
-- Hourly slots for today and tomorrow, 08:00-20:00 (12 slots per day per venue)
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
WHERE v.id BETWEEN 1 AND 25;

-- ---------------------------------------------------------------------
-- One confirmed booking (tomorrow 10:00 at the first turf)
-- ---------------------------------------------------------------------
INSERT IGNORE INTO bookings (id, user_id, slot_id, status, created_at)
SELECT 1, 27, ts.id, 'CONFIRMED', NOW()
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
UNION ALL SELECT 'bookings', COUNT(*) FROM bookings
UNION ALL SELECT 'notifications', COUNT(*) FROM notifications;