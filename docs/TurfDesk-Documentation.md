# Turf Reservation System
## Project Documentation

**Version:** 1.0.0  
**Application:** TurfDesk (`turf-desk-reservation`)  
**Document date:** 15 December 2026  
**Stack:** Spring Boot 3.3.5, Spring MVC + JSP/JSTL, Spring Data JPA, Spring Security + JWT, MySQL 8

---

## Table of Contents

1. [Introduction](#1-introduction)
2. [Key Features](#2-key-features)
3. [Technology Stack](#3-technology-stack)
4. [System Architecture](#4-system-architecture)
5. [Project Structure](#5-project-structure)
6. [Database Design](#6-database-design)
7. [Roles, Demo Accounts and Access Control](#7-roles-demo-accounts-and-access-control)
8. [Security](#8-security)
9. [Web Interface](#9-web-interface)
10. [REST API Reference](#10-rest-api-reference)
11. [Notification Subsystem](#11-notification-subsystem)
12. [Validation and Business Rules](#12-validation-and-business-rules)
13. [Configuration](#13-configuration)
14. [Installation and Running](#14-installation-and-running)
15. [Testing and Postman Collection](#15-testing-and-postman-collection)
16. [Troubleshooting](#16-troubleshooting)
17. [Future Enhancements](#17-future-enhancements)

---

## 1. Introduction

TurfDesk is a full-stack web application and REST API for booking hourly sports-turf slots.
Venue owners publish venues and generate hourly slots; customers browse and search venues,
reserve available slots, cancel bookings, and receive notifications. Administrators manage
venues, slots and bookings across the whole platform.

The project demonstrates a layered Spring Boot architecture:

- Browser-facing server-rendered pages (JSP + JSTL + Bootstrap 5)
- Stateless JSON REST API secured with JWT Bearer tokens
- Session-based form login with CSRF protection for web pages
- MySQL persistence through Spring Data JPA/Hibernate
- Transactional business rules with concurrency-safe double-booking prevention

---

## 2. Key Features

### Customer (USER)
- Register, log in and log out.
- Browse active venues and filter by type/city.
- View hourly slots for a selected date with live availability.
- Book an available slot and cancel an existing booking.
- View all personal bookings.
- Receive booking-confirmation notifications immediately on booking and reminder
  notifications ~30 minutes before a confirmed slot starts.
- Notification page with unread badge, mark-as-read and mark-all-as-read actions.

### Venue Owner (OWNER)
- Everything a customer can do.
- Owner dashboard listing own venues and reservations for those venues.
- Create, edit and delete own venues (delete is blocked when bookings exist).
- Generate hourly slots in bulk for a venue/date/hour range.
- Manage venue details; deactivate venues to hide them from public search.

### Administrator (ADMIN)
- All owner capabilities.
- Admin venue list including inactive venues with filters.
- Create, edit, delete, activate/deactivate any venue.
- Full CRUD for individual time slots plus bulk slot generation.
- View all bookings and cancel any booking.
- Hard-delete bookings.
- Access to admin-only routes (`/admin/**`).

### Platform
- Spring Boot 3.3.5, packaged as a deployable WAR and runnable with embedded Tomcat.
- MySQL 8 database schema auto-initialized from `schema.sql`.
- Idempotent demo-data seeding on startup.
- Bean Validation on forms and REST payloads.
- Consistent JSON error responses with HTTP status codes.
- Global `@ControllerAdvice` for API errors and unread-notification badge count.

---

## 3. Technology Stack

| Layer | Technology |
|---|---|
| Framework | Spring Boot 3.3.5 |
| Build | Apache Maven (`pom.xml`, Maven Wrapper `mvnw` / `mvnw.cmd`) |
| Packaging | WAR (also executable via embedded Tomcat) |
| Web MVC | Spring MVC, JSP, JSTL (Jakarta Tags), Spring Security Taglibs |
| Frontend styling | Bootstrap 5.3.3 (CDN) |
| Persistence | Spring Data JPA, Hibernate 6 |
| Database | MySQL 8 (H2 in MySQL mode for tests) |
| Security | Spring Security 6, BCrypt, JJWT 0.12.5 (HS256) |
| Validation | Jakarta Bean Validation (`@Valid`, `@NotBlank`, `@Email`, etc.) |
| Scheduling | Spring `@Scheduled` |
| Logging | SLF4J / Logback |
| Testing | JUnit 5, Spring Boot Test |
| API testing | Postman collection in `docs/TurfDesk.postman_collection.json` |

**Requirements:** Java 17 or newer (tested with Java 24) and MySQL 8.x running on
`localhost:3306`.

---

## 4. System Architecture

### Layered architecture

```
Browser / API client
        |
        v
+----------------------------------------------+
| Security Filter Chain                         |
|  /api/** -> stateless JWT chain               |
|  web     -> session form-login chain + CSRF   |
|  JwtAuthenticationFilter on both              |
+----------------------------------------------+
        |
        v
+----------------------------------------------+
| Controllers                                   |
|  API: AuthRestController, VenueRestController,|
|       BookingRestController                   |
|  Web: HomeController, AuthController,         |
|       BookingWebController, OwnerWebController,|
|       AdminWebController,                     |
|       NotificationWebController               |
|  Advice: GlobalExceptionHandler,              |
|          GlobalModelAttributes                |
+----------------------------------------------+
        |
        v
+----------------------------------------------+
| Services                                      |
|  UserService, VenueService, TimeSlotService,  |
|  BookingService, NotificationService          |
+----------------------------------------------+
        |
        v
+----------------------------------------------+
| Repositories (Spring Data JPA)                |
|  User, Venue, TimeSlot, Booking, Notification |
+----------------------------------------------+
        |
        v
+----------------------------------------------+
| MySQL 8 database (turf_desk_db)               |
+----------------------------------------------+

Background: NotificationScheduler -> BookingRepository / NotificationRepository
Views:      JSP files -> WEB-INF/jsp/*.jsp
```

All requests follow the **controller → service → repository** pattern. DTOs isolate the
API/form contract from JPA entities.

---

## 5. Project Structure

```
Turf_Project/
├── pom.xml
├── mvnw, mvnw.cmd, .mvn/
├── app.log
├── README.md
├── docs/
│   ├── TurfDesk.postman_collection.json
│   ├── TurfDesk-Documentation.md
│   ├── TurfDesk-Documentation.html
│   └── TurfDesk-Documentation.pdf
├── sql/
│   └── turf_desk_sample_data.sql
└── src/
    ├── main/
    │   ├── java/com/reservation/
    │   │   ├── TurfDeskApplication.java
    │   │   ├── config/
    │   │   │   ├── CustomUserDetailsService.java
    │   │   │   ├── DataSeeder.java
    │   │   │   ├── NotificationScheduler.java
    │   │   │   └── SecurityConfig.java
    │   │   ├── controller/
    │   │   │   ├── api/
    │   │   │   │   ├── AuthRestController.java
    │   │   │   │   ├── BookingRestController.java
    │   │   │   │   └── VenueRestController.java
    │   │   │   └── web/
    │   │   │       ├── AdminWebController.java
    │   │   │       ├── AuthController.java
    │   │   │       ├── BookingWebController.java
    │   │   │       ├── GlobalModelAttributes.java
    │   │   │       ├── HomeController.java
    │   │   │       ├── NotificationWebController.java
    │   │   │       └── OwnerWebController.java
    │   │   ├── dto/
    │   │   │   ├── ApiErrorResponse.java
    │   │   │   ├── AuthResponse.java
    │   │   │   ├── BookingResponse.java
    │   │   │   ├── CreateBookingRequest.java
    │   │   │   ├── CreateVenueRequest.java
    │   │   │   ├── GenerateSlotsRequest.java
    │   │   │   ├── LoginRequest.java
    │   │   │   ├── RegisterRequest.java
    │   │   │   ├── SlotForm.java
    │   │   │   ├── TimeSlotResponse.java
    │   │   │   ├── UserProfileResponse.java
    │   │   │   ├── VenueForm.java
    │   │   │   └── VenueResponse.java
    │   │   ├── entity/
    │   │   │   ├── Booking.java
    │   │   │   ├── BookingStatus.java
    │   │   │   ├── Notification.java
    │   │   │   ├── Role.java
    │   │   │   ├── TimeSlot.java
    │   │   │   ├── User.java
    │   │   │   ├── Venue.java
    │   │   │   └── VenueType.java
    │   │   ├── exception/
    │   │   │   ├── BusinessRuleException.java
    │   │   │   ├── GlobalExceptionHandler.java
    │   │   │   ├── ResourceNotFoundException.java
    │   │   │   ├── SlotAlreadyBookedException.java
    │   │   │   └── UnauthorizedActionException.java
    │   │   ├── repository/
    │   │   │   ├── BookingRepository.java
    │   │   │   ├── NotificationRepository.java
    │   │   │   ├── TimeSlotRepository.java
    │   │   │   ├── UserRepository.java
    │   │   │   └── VenueRepository.java
    │   │   ├── security/
    │   │   │   ├── JwtAuthenticationFilter.java
    │   │   │   ├── JwtService.java
    │   │   │   ├── RestAccessDeniedHandler.java
    │   │   │   └── RestAuthenticationEntryPoint.java
    │   │   └── service/
    │   │       ├── BookingService.java
    │   │       ├── NotificationService.java
    │   │       ├── TimeSlotService.java
    │   │       ├── UserService.java
    │   │       └── VenueService.java
    │   └── resources/
    │       ├── application.properties
    │       ├── messages.properties
    │       └── schema.sql
    │   └── webapp/WEB-INF/jsp/
    │       ├── admin/ (bookings.jsp, slot-form.jsp, slots.jsp, venues.jsp)
    │       ├── includes/ (header.jsp, footer.jsp)
    │       ├── index.jsp
    │       ├── login.jsp
    │       ├── my-bookings.jsp
    │       ├── notifications.jsp
    │       ├── owner-dashboard.jsp
    │       ├── register.jsp
    │       ├── venue-detail.jsp
    │       └── venue-form.jsp
    └── test/
        ├── java/com/reservation/
        │   ├── BookingServiceTest.java
        │   └── JwtServiceTest.java
        └── resources/application-test.properties
```

---

## 6. Database Design

### Tables

#### `users`
Unified account table for all roles (`USER`, `OWNER`, `ADMIN`).

| Column | Type | Constraints |
|---|---|---|
| `id` | BIGINT | PK, AUTO_INCREMENT |
| `name` | VARCHAR(100) | NOT NULL |
| `email` | VARCHAR(150) | NOT NULL, UNIQUE |
| `password_hash` | VARCHAR(255) | NOT NULL (BCrypt) |
| `role` | VARCHAR(20) | NOT NULL, DEFAULT `USER`, CHECK in (`USER`,`OWNER`,`ADMIN`) |
| `created_at` | TIMESTAMP | NOT NULL, DEFAULT CURRENT_TIMESTAMP |

#### `venues`

| Column | Type | Constraints |
|---|---|---|
| `id` | BIGINT | PK, AUTO_INCREMENT |
| `owner_id` | BIGINT | NOT NULL, FK → `users(id)` |
| `name` | VARCHAR(150) | NOT NULL |
| `type` | VARCHAR(30) | NOT NULL, CHECK in (`TURF`) |
| `address` | VARCHAR(255) | NOT NULL |
| `city` | VARCHAR(100) | NOT NULL |
| `hourly_rate` | DECIMAL(10,2) | NOT NULL |
| `description` | TEXT | nullable |
| `is_active` | BOOLEAN | NOT NULL, DEFAULT TRUE |
| `created_at` | TIMESTAMP | NOT NULL, DEFAULT CURRENT_TIMESTAMP |

> Note: the Java enum `VenueType` currently exposes `TURF` ("Sports Turf"). The schema
> The CHECK constraint mirrors `VenueType`, which currently contains only `TURF`.

#### `time_slots`

| Column | Type | Constraints |
|---|---|---|
| `id` | BIGINT | PK, AUTO_INCREMENT |
| `venue_id` | BIGINT | NOT NULL, FK → `venues(id)` ON DELETE CASCADE |
| `slot_date` | DATE | NOT NULL |
| `start_time` | TIME | NOT NULL |
| `end_time` | TIME | NOT NULL |
| `price` | DECIMAL(10,2) | NOT NULL |
| — | UNIQUE | `uq_venue_date_start (venue_id, slot_date, start_time)` |

#### `bookings`

| Column | Type | Constraints |
|---|---|---|
| `id` | BIGINT | PK, AUTO_INCREMENT |
| `user_id` | BIGINT | NOT NULL, FK → `users(id)` (booking customer) |
| `slot_id` | BIGINT | NOT NULL, FK → `time_slots(id)` |
| `status` | VARCHAR(20) | NOT NULL, DEFAULT `CONFIRMED`, CHECK in (`CONFIRMED`,`CANCELLED`) |
| `active_lock` | TINYINT | generated STORED column: `IF(status='CONFIRMED', 1, NULL)` |
| `created_at` | TIMESTAMP | NOT NULL, DEFAULT CURRENT_TIMESTAMP |
| `cancelled_at` | TIMESTAMP | nullable |
| — | UNIQUE | `uq_active_slot_booking (slot_id, active_lock)` |

#### `notifications`

| Column | Type | Constraints |
|---|---|---|
| `id` | BIGINT | PK, AUTO_INCREMENT |
| `user_id` | BIGINT | NOT NULL, FK → `users(id)` (recipient) |
| `message` | VARCHAR(500) | NOT NULL |
| `is_read` | BOOLEAN | NOT NULL, DEFAULT FALSE |
| `created_at` | TIMESTAMP | NOT NULL, DEFAULT CURRENT_TIMESTAMP |
| `related_booking_id` | BIGINT | nullable |

### Entity relationships

```
User (1) ───< Venue (owner)          (User.venues / Venue.owner)
User (1) ───< Booking (customer)     (User.bookings / Booking.user)
User (1) ───< Notification (recipient)
Venue (1) ───< TimeSlot              (Venue.slots / TimeSlot.venue)
TimeSlot (1) ───< Booking            (TimeSlot.bookings / Booking.slot)
Notification.relatedBookingId -> Booking.id (logical reference, no FK)
```

### Double-booking prevention

The core business rule is enforced at two levels:

1. **Service level:** `BookingService.bookSlot()` locks the time slot row with a
   pessimistic write lock (`SELECT ... FOR UPDATE`), checks whether the slot is already
   confirmed, and rejects it with `SlotAlreadyBookedException`.
2. **Database level:** `bookings.active_lock` is a generated column equal to `1` for
   `CONFIRMED` bookings and `NULL` for `CANCELLED` bookings. The unique index on
   `(slot_id, active_lock)` allows multiple `NULL` values but only one `(slot_id, 1)`,
   making concurrent double-booking impossible. A `DataIntegrityViolationException` is
   translated to the same conflict error.

Cancelling a booking sets status to `CANCELLED` and `cancelled_at`, causing
`active_lock` to become `NULL` and freeing the slot for re-booking.

### Schema initialization and seeding

- `src/main/resources/schema.sql` is executed on every startup
  (`spring.sql.init.mode=always`) and uses `CREATE TABLE IF NOT EXISTS`.
- `sql/turf_desk_sample_data.sql` provides the same schema plus 25 sample venues across
  Maharashtra, 25 owners, an admin, a demo user, hourly slots and a sample booking.
- `DataSeeder` (active outside the `test` profile) idempotently ensures the demo
  accounts, one venue with today/tomorrow slots and one demo booking.

---

## 7. Roles, Demo Accounts and Access Control

All demo passwords are `password123`.

| Role | Email | Permissions |
|---|---|---|
| ADMIN | `admin@example.com` | Everything: all venues/slots/bookings, admin pages, owner pages |
| OWNER | `owner@example.com` (plus `owner2@example.com` ... `owner25@example.com` in sample SQL) | Manage own venues and slots, view reservations for own venues, book/cancel own bookings |
| USER | `user@example.com` | Browse/search venues, book/cancel slots, own bookings, notifications |

Registration via `/register` or `POST /api/v1/auth/register` supports `USER` and `OWNER`
only; `ADMIN` cannot be self-registered.

### Access matrix

| Resource / Action | Public | USER | OWNER | ADMIN |
|---|---|---|---|---|
| `/`, `/venues/**` | Yes | Yes | Yes | Yes |
| `GET /api/v1/venues/**` | Yes | Yes | Yes | Yes |
| `POST /api/v1/auth/**` (login/register) | Yes | Yes | Yes | Yes |
| `/bookings/my`, `POST /bookings/book` | No | Yes | Yes | Yes |
| `/notifications/**` | No | Yes | Yes | Yes |
| `/api/v1/bookings/**` (create/my/get/cancel) | No | Yes | Yes | Yes |
| `DELETE /api/v1/bookings/{id}` | No | No | No | Yes |
| `/owner/**` | No | No | Yes | Yes |
| `POST/PUT/DELETE /api/v1/venues/**` | No | No | Yes (own) | Yes |
| `/admin/**` | No | No | No | Yes |
| `/api/v1/admin/**` | No | No | No | Yes |

Ownership checks are also enforced in services (e.g. an owner can only edit or delete
their own venue; only the booker, venue owner or admin may view or cancel a booking).

---

## 8. Security

### Two security filter chains (`SecurityConfig`)

1. **API chain (`/api/**`, order 1):**
   - Stateless (`SessionCreationPolicy.STATELESS`)
   - CSRF disabled
   - JSON `401`/`403` responses via `RestAuthenticationEntryPoint` and
     `RestAccessDeniedHandler`
   - Public: `POST /api/v1/auth/login`, `POST /api/v1/auth/register`,
     `GET /api/v1/venues/**`
   - Writes to venues require `OWNER`/`ADMIN`; booking hard-delete requires `ADMIN`;
     `/api/v1/admin/**` requires `ADMIN`; everything else requires authentication
   - `JwtAuthenticationFilter` runs before `UsernamePasswordAuthenticationFilter`

2. **Web chain (everything else, order 2):**
   - Session-based form login at `/login` with `email`/`password` parameters
   - Role-based success redirect: ADMIN → `/admin/venues`, OWNER → `/owner/dashboard`,
     USER → `/`
   - CSRF enabled; JSP POST forms include hidden `_csrf` fields
   - Logout: `POST /logout` → redirect `/?logout`
   - Public: `/`, `/login`, `/register`, `/venues/**`, static assets, `/error`
   - `/admin/**` requires `ADMIN`; `/owner/**` requires `OWNER` or `ADMIN`
   - JWT filter also runs, so a Bearer token can authenticate web requests

### JWT details (`JwtService`)

- Algorithm: HS256 with a secret of at least 32 bytes (`app.jwt.secret`).
- Default lifetime: 24 hours (`app.jwt.expiration-ms=86400000`).
- Claims:
  - `sub` — user email
  - `uid` — user id
  - `name` — display name
  - `role` — `USER`, `OWNER` or `ADMIN`
  - `iat`, `exp` — issued-at and expiry timestamps
- Validation checks signature, expiry and that the token subject matches the loaded user.
- Logout for JWT is client-side (discard token); server returns a confirmation message.

### Password storage

Passwords are hashed with `BCryptPasswordEncoder`. Password hashes are never returned by
API responses.

### CSRF

Web forms (login, logout, booking, cancel, venue/slot forms, notification mark-as-read
forms) include the hidden `_csrf` parameter. API routes under `/api/**` are exempt.

---

## 9. Web Interface

Server-rendered JSP pages use Bootstrap 5.3.3, a shared header/footer, alerts for
flash messages (`successMessage`, `errorMessage`) and a navbar with role-aware links
and an unread-notification badge.

| URL | Access | Description |
|---|---|---|
| `GET /` | Public | Venue list with filters by type and city |
| `GET /venues/{id}?date=YYYY-MM-DD` | Public | Venue details and hourly slots for selected date; book button for authenticated users |
| `GET /login` | Public | Login form |
| `POST /login` | Public | Authenticate (form login) |
| `GET /register` | Public | Registration form |
| `POST /register` | Public | Register USER/OWNER account |
| `POST /logout` | Authenticated | Logout |
| `GET /bookings/my` | Authenticated | Current user's bookings with cancel action |
| `POST /bookings/book` | Authenticated | Book a slot (`slotId`, `venueId`, `date`) |
| `POST /bookings/{id}/cancel` | Authenticated | Cancel own/owned booking |
| `GET /notifications` | Authenticated | List notifications with unread count |
| `POST /notifications/{id}/read` | Authenticated | Mark one notification as read |
| `POST /notifications/read-all` | Authenticated | Mark all notifications as read |
| `GET /owner/dashboard` | OWNER/ADMIN | Own venues, slot generator and reservations |
| `GET /owner/venues/new` | OWNER/ADMIN | Create venue form |
| `POST /owner/venues` | OWNER/ADMIN | Create venue |
| `GET /owner/venues/{id}/edit` | OWNER/ADMIN | Edit venue form |
| `POST /owner/venues/{id}` | OWNER/ADMIN | Update venue |
| `POST /owner/venues/{id}/delete` | OWNER/ADMIN | Delete venue if no bookings |
| `POST /owner/venues/{id}/slots` | OWNER/ADMIN | Bulk generate hourly slots |
| `GET /admin/venues` | ADMIN | Venue list with filters (including inactive) |
| `GET /admin/venues/new` | ADMIN | Create venue form |
| `POST /admin/venues` | ADMIN | Create venue |
| `GET /admin/venues/{id}/edit` | ADMIN | Edit venue form |
| `POST /admin/venues/{id}` | ADMIN | Update venue |
| `POST /admin/venues/{id}/delete` | ADMIN | Delete venue if no bookings |
| `POST /admin/venues/{id}/toggle` | ADMIN | Activate/deactivate venue |
| `GET /admin/slots?venueId=&date=` | ADMIN | Slot list and bulk generation form |
| `POST /admin/slots` | ADMIN | Create single slot |
| `GET /admin/slots/{id}/edit` | ADMIN | Edit slot form |
| `POST /admin/slots/{id}` | ADMIN | Update slot |
| `POST /admin/slots/{id}/delete` | ADMIN | Delete slot if no booking history |
| `POST /admin/slots/generate` | ADMIN | Bulk generate hourly slots |
| `GET /admin/bookings` | ADMIN | All bookings list |
| `POST /admin/bookings/{id}/cancel` | ADMIN | Cancel any booking |

### JSP pages

| File | Purpose |
|---|---|
| `includes/header.jsp` | HTML head, navbar, role links, notification badge, alerts, container start |
| `includes/footer.jsp` | Container close, Bootstrap JS bundle |
| `index.jsp` | Venue search/browse |
| `venue-detail.jsp` | Venue info, date selector, slot cards and booking form |
| `login.jsp` | Login form and demo credentials hint |
| `register.jsp` | Registration form |
| `my-bookings.jsp` | User booking table with cancel forms |
| `notifications.jsp` | Notification table with unread badges and read actions |
| `owner-dashboard.jsp` | Owner venue and reservation management |
| `venue-form.jsp` | Shared admin/owner venue create/edit form |
| `admin/venues.jsp` | Admin venue list |
| `admin/slots.jsp` | Admin slot list and generation |
| `admin/slot-form.jsp` | Admin slot create/edit form |
| `admin/bookings.jsp` | Admin bookings list |

---

## 10. REST API Reference

**Base URL:** `http://localhost:8080/api/v1`  
**Content type:** `application/json`  
**Authenticated endpoints:** send `Authorization: Bearer <token>`

### 10.1 Authentication

#### `POST /auth/login` (public)
Request:
```json
{ "email": "user@example.com", "password": "password123" }
```
Response `200 OK`:
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "tokenType": "Bearer",
  "expiresInSeconds": 86400,
  "user": { "id": 27, "name": "Sam Player", "email": "user@example.com", "role": "USER" }
}
```
Invalid credentials return `401 Unauthorized`.

#### `POST /auth/register` (public)
Request:
```json
{
  "name": "New Player",
  "email": "new@example.com",
  "password": "secret123",
  "role": "USER"
}
```
Creates a `USER` or `OWNER` account and returns `201 Created` with the same shape as login.
Duplicate email returns `400 Bad Request`; validation failures return `400` with
`fieldErrors`.

#### `GET /auth/me` (authenticated)
Returns the current user profile: `{ id, name, email, role }`.

#### `POST /auth/logout` (authenticated)
Returns `200 OK` with a message that the JWT should be discarded client-side.

### 10.2 Venues

| Method | Endpoint | Auth | Description |
|---|---|---|---|
| `GET` | `/venues?type=TURF&city=Pune` | Public | Search active venues (optional filters) |
| `GET` | `/venues/{id}` | Public | Get venue by id (`404` if missing) |
| `POST` | `/venues` | OWNER/ADMIN | Create venue → `201 Created` |
| `PUT` | `/venues/{id}` | OWNER/ADMIN (own or admin) | Update venue |
| `DELETE` | `/venues/{id}` | OWNER/ADMIN (own or admin) | Delete venue; `400` if it has bookings |
| `GET` | `/venues/{id}/slots?date=YYYY-MM-DD` | Public | Slots for date (default today) with `available` flag |
| `POST` | `/venues/{id}/slots/generate` | OWNER/ADMIN (own or admin) | Bulk-generate hourly slots → `201` |

Venue create/update body:
```json
{
  "name": "Demo Arena",
  "type": "TURF",
  "address": "1 Test Road",
  "city": "Pune",
  "hourlyRate": 900.00,
  "description": "Floodlit 5-a-side turf"
}
```
Venue response:
```json
{
  "id": 26,
  "name": "Demo Arena",
  "type": "TURF",
  "typeLabel": "Sports Turf",
  "address": "1 Test Road",
  "city": "Pune",
  "hourlyRate": 900.00,
  "description": "Floodlit 5-a-side turf",
  "ownerName": "Alex Owner",
  "active": true
}
```
Slot generation body:
```json
{ "slotDate": "2026-12-20", "startHour": 8, "endHour": 12 }
```
`startHour` is 0–23, `endHour` is 1–24 and must be greater than `startHour`; existing
slots at the same start time are skipped. End hour `24` is stored as `23:59`.

Slot response:
```json
{
  "id": 1048,
  "venueId": 2,
  "slotDate": "2026-12-15",
  "startTime": "20:00:00",
  "endTime": "21:00:00",
  "price": 1100.00,
  "available": false
}
```

### 10.3 Bookings

| Method | Endpoint | Auth | Description |
|---|---|---|---|
| `POST` | `/bookings` | Authenticated | Book a slot; body `{ "slotId": 1048 }` → `201`; `409` if already booked |
| `GET` | `/bookings/my` | Authenticated | Current user's bookings |
| `GET` | `/bookings/{id}` | Booker / venue owner / ADMIN | Get one booking (`403` otherwise) |
| `PATCH` | `/bookings/{id}/cancel` | Booker / venue owner / ADMIN | Cancel booking |
| `DELETE` | `/bookings/{id}` | ADMIN | Hard-delete booking → `204` |

Booking response:
```json
{
  "id": 5,
  "slotId": 1048,
  "venueId": 2,
  "venueName": "Elite Football Arena",
  "venueCity": "Pune",
  "userName": "Sam Player",
  "slotDate": "2026-12-15",
  "startTime": "20:00:00",
  "endTime": "21:00:00",
  "price": 1100.00,
  "status": "CONFIRMED",
  "createdAt": "2026-12-15T14:10:00Z",
  "cancelledAt": null
}
```

### 10.4 Error responses

All API errors use `ApiErrorResponse`:
```json
{
  "status": 400,
  "error": "Validation Failed",
  "message": "Invalid request payload",
  "timestamp": "2026-12-15T14:10:00Z",
  "fieldErrors": { "name": "Venue name is required" }
}
```

| Status | When |
|---|---|
| `400 Bad Request` | Validation failure, malformed JSON, invalid enum/date/type, business-rule violation |
| `401 Unauthorized` | Missing/invalid/expired JWT, bad login credentials |
| `403 Forbidden` | Authenticated but lacking role or resource ownership |
| `404 Not Found` | Venue, slot, booking or user not found |
| `409 Conflict` | Slot already booked or unique constraint conflict |
| `500 Internal Server Error` | Unexpected server error |

### 10.5 curl examples

```bash
# Login as user
TOKEN=$(curl -s -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"user@example.com","password":"password123"}' | jq -r .token)

# List active venues in Pune
curl -s "http://localhost:8080/api/v1/venues?city=Pune"

# Slots for a venue on a date
curl -s "http://localhost:8080/api/v1/venues/1/slots?date=2026-12-16"

# Book a slot
curl -s -X POST http://localhost:8080/api/v1/bookings \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"slotId":20}'

# My bookings
curl -s http://localhost:8080/api/v1/bookings/my \
  -H "Authorization: Bearer $TOKEN"
```

---

## 11. Notification Subsystem

### Entities and storage

`Notification` stores the recipient (`user_id`), message, read flag (`is_read`),
creation timestamp and optional `related_booking_id`.

### Notification events

1. **Booking confirmation (immediate):** `BookingService.bookSlot()` creates a
   notification addressed to the booking user (never the venue owner) inside the same
   transaction:
   `Booking confirmed: <venue> on <date> from <start> to <end>.`
2. **Upcoming booking reminder (scheduled):** `NotificationScheduler` runs every 60
   seconds and finds `CONFIRMED` bookings whose slot starts 29–31 minutes later. For each
   booking not already notified, it creates:
   `Reminder: Your booking at <venue> starts at <start>. Please arrive 15 minutes early (by <time>) for check-in.`
   The recipient is `booking.getUser()` — the customer who booked the slot.
   Duplicate reminders are prevented by checking existing notifications with the same
   `related_booking_id`.

### Notification web UI

- Navbar link `/notifications` displays an unread-count badge from
  `GlobalModelAttributes` (`unreadNotificationCount` computed for the authenticated
  principal).
- `/notifications` lists notifications newest-first, shows unread styling/badge, and
  provides **Mark as read** per notification and **Mark all as read**.
- POST forms include CSRF tokens; mark-as-read verifies ownership before updating.
- `Service` methods: `create`, `getUserNotifications`, `getUnreadNotifications`,
  `getRecentUnreadNotifications`, `getUnreadCount`, `markAsRead`, `markAllAsRead`.

---

## 12. Validation and Business Rules

### Bean Validation

| DTO/Form | Rules |
|---|---|
| `RegisterRequest` | `@NotBlank` name/email/password, `@Email`, `@Size` name ≤100, email ≤150, password 6–100, `@NotNull` role |
| `LoginRequest` | `@NotBlank` email/password, `@Email`, `@Size(min=6)` password |
| `CreateVenueRequest` / `VenueForm` | `@NotBlank` name/address/city, `@Size` limits, `@NotNull` type, `@NotNull`/`@DecimalMin("0.01")` hourlyRate |
| `GenerateSlotsRequest` | `@NotNull`/`@FutureOrPresent` slotDate, startHour 0–23, endHour 1–24 |
| `SlotForm` | `@NotNull` venueId/slotDate/startHour/endHour/price, `@FutureOrPresent` date, hour ranges, price ≥0.01 |
| `CreateBookingRequest` | `@NotNull` slotId |

Form conversion errors (e.g. text entered for a numeric field) are mapped to friendly
messages in `messages.properties`.

### Service-level business rules

- A slot cannot be booked if its venue is inactive.
- Past slots cannot be booked or cancelled.
- A slot already `CONFIRMED` cannot be booked again (service check + DB unique constraint).
- Cancelling an already cancelled booking is rejected.
- Venue can only be created by `OWNER` or `ADMIN`; only the owner or an `ADMIN` can
  update/delete/deactivate it.
- A venue with existing bookings cannot be deleted (deactivate instead).
- A slot with any booking history cannot be deleted.
- Duplicate slot start time for the same venue/date is rejected.
- A slot cannot be moved to another venue during update.
- Only the booker, venue owner or ADMIN may view/cancel a booking.
- Only ADMIN may hard-delete a booking.
- Bulk generation skips duplicate slot times and requires valid, increasing hour range.

---

## 13. Configuration

`src/main/resources/application.properties`:

| Property | Default | Purpose |
|---|---|---|
| `server.port` | `8080` | HTTP port |
| `spring.datasource.url` | `jdbc:mysql://localhost:3306/turf_desk_db?...` (`DB_URL`) | JDBC URL |
| `spring.datasource.username` | `root` (`DB_USERNAME`) | DB user |
| `spring.datasource.password` | `Bhavesh` (`DB_PASSWORD`) | DB password |
| `spring.jpa.hibernate.ddl-auto` | `validate` | Hibernate validates schema created by `schema.sql` |
| `spring.jpa.show-sql` | `true` | Log SQL statements |
| `spring.jpa.open-in-view` | `false` | Disable OSIV |
| `spring.sql.init.mode` | `always` | Run `schema.sql` at startup |
| `spring.mvc.view.prefix/suffix` | `/WEB-INF/jsp/`, `.jsp` | JSP view resolver |
| `app.jwt.secret` | dev default (`JWT_SECRET`) | HS256 signing key (≥32 bytes) |
| `app.jwt.expiration-ms` | `86400000` (`JWT_EXPIRATION_MS`) | Token lifetime |

Environment overrides (PowerShell example):
```powershell
$env:DB_USERNAME="root"; $env:DB_PASSWORD="yourpassword"
$env:JWT_SECRET="a-long-production-secret-at-least-32-bytes"
```

Test profile (`src/test/resources/application-test.properties`) uses in-memory H2 in
MySQL compatibility mode with `ddl-auto=create-drop` and SQL init disabled.

---

## 14. Installation and Running

### Prerequisites
- JDK 17+ (JDK 24 used in development)
- MySQL 8.x running locally (or adjust `DB_URL`)
- Maven is optional — the Maven wrapper is included

### Steps

1. **Optional: load the full sample database**
   ```bash
   mysql -u root -p < sql/turf_desk_sample_data.sql
   ```
   Or let the app create the database/schema (`createDatabaseIfNotExist=true`).

2. **Configure database credentials** (if different from defaults):
   ```powershell
   $env:DB_USERNAME="root"; $env:DB_PASSWORD="yourpassword"
   ```

3. **Run the application**
   ```powershell
   .\mvnw.cmd spring-boot:run
   ```
   ```bash
   ./mvnw spring-boot:run
   ```

4. Open <http://localhost:8080> and log in with a demo account.

### Build and package

```powershell
.\mvnw.cmd clean package              # runs tests and builds target/turf-desk-reservation-1.0.0.war
.\mvnw.cmd -DskipTests package        # build without tests
java -jar target\turf-desk-reservation-1.0.0.war   # run executable WAR
```

The WAR can also be deployed to an external Servlet container (Tomcat 10+) because
`TurfDeskApplication` extends `SpringBootServletInitializer`.

---

## 15. Testing and Postman Collection

### Automated tests

```powershell
.\mvnw.cmd test
```

- `BookingServiceTest` (Spring Boot test, H2 in MySQL mode, transactional):
  - booking succeeds and creates a confirmation notification for the booking user
    (not the venue owner)
  - duplicate booking throws `SlotAlreadyBookedException`
  - cancelling frees the slot so another user can re-book
- `JwtServiceTest`:
  - token generation and claims (subject, uid, name, role)
  - expiration and validity checks
  - rejection of tampered tokens, wrong-secret tokens, expired tokens and wrong user

### Postman

Import `docs/TurfDesk.postman_collection.json`. Run it top-to-bottom: venue deletion is in the final `6. Cleanup` folder so the venue stays available for the slot and booking folders. The collection logs in as admin/user,
stores JWTs in collection variables, exercises auth, venue CRUD, slot generation,
booking (including the `409` double-booking case), cancellation, cleanup and
`401`/`403` security checks.

---

## 16. Troubleshooting

| Symptom | Possible cause / fix |
|---|---|
| App fails to start with DB connection error | MySQL is not running or credentials/URL are wrong. Check `DB_USERNAME`, `DB_PASSWORD`, `DB_URL` and that port 3306 is open. |
| `Schema-validation` error on startup | Database schema is out of sync with entities. Re-run `sql/turf_desk_sample_data.sql` or `schema.sql`; check the `notifications` table exists. |
| `401` on API call | Missing/expired token or missing `Authorization: Bearer <token>` header. Log in again. |
| `403` on web form submit | Missing CSRF token in custom form; include `${_csrf.parameterName}` / `${_csrf.token}` hidden field. |
| Port 8080 already in use | Stop the running process or start with `--server.port=8081`. |
| Notifications page returns 500 | Check JSP EL expressions and server log; valid JSTL syntax is required (e.g. `${not empty notifications}`). |
| Notification belongs to wrong account | Verify `notifications.user_id` matches the booking's `user_id`; reminders are always sent to `booking.getUser()`. Existing old rows may reflect bookings made by that account. |
| `409 Conflict` on booking | The slot is already booked by another confirmed booking. Pick another slot or cancel the existing booking. |

---

## 17. Future Enhancements

- Online payments and refunds for bookings.
- Email/SMS/push delivery for notifications.
- Recurring slot generation and holiday/blackout dates.
- Owner analytics dashboard (revenue, occupancy, peak hours).
- Venue images, ratings and reviews.
- Support for additional venue types (e.g. co-working desks) and multiple sports.
- Refresh-token rotation and token revocation for JWT logout.
- Pagination and search for bookings and venues at scale.
- Docker Compose setup for one-command app + MySQL startup.
- OpenAPI/Swagger specification generated from controllers.

---

*End of document — TurfDesk Reservation System v1.0.0*
