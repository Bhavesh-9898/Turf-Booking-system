# Turf Reservation System

Hourly slot reservation web application **and** REST API for local sports turfs,
built with **Spring Boot 3.3 (Maven)**, **Spring MVC + JSP/JSTL + Bootstrap 5**,
**Spring Data JPA**, **Spring Security with JWT**, and **MySQL 8**.

Full documentation: [`docs/TurfDesk-Documentation.md`](docs/TurfDesk-Documentation.md)  
File-by-file reference: [`docs/TurfDesk-File-Reference.md`](docs/TurfDesk-File-Reference.md)  
Animated end-to-end workflow diagram: [`docs/TurfDesk-Workflow-Animated.html`](docs/TurfDesk-Workflow-Animated.html) — open in a browser; press **Play tour**, step through 8 scenarios, and click any node to inspect/open its source file.

---

## 1. Features

- Server-rendered JSP pages with session login, CSRF protection, and Bootstrap 5 styling.
- Stateless REST API secured with HS256 JWT Bearer tokens (`/api/v1/**`).
- Three roles: `USER`, `OWNER`, `ADMIN` stored in a single `users` table (`Role` enum).
- Venue CRUD for owners/admins via web pages and REST API.
- Hourly slot management: single-slot create/edit/delete and bulk hourly generation.
- Booking workflow: book available slot, prevent double-booking at service + database level,
  cancel, re-book after cancellation, and hard-delete by admin.
- In-app notifications: confirmation on booking, unread badge, mark read / mark all read,
  and a scheduled reminder ~30 minutes before a confirmed slot starts.
- Bean Validation on JSP forms and REST payloads.
- Consistent JSON error responses for API requests.

---

## 2. Roles and demo accounts

All demo passwords are `password123`.

| Role | Email | Can do |
|---|---|---|
| `ADMIN` | `admin@example.com` | Everything: venue/slot CRUD, all bookings, admin and owner pages |
| `OWNER` | `owner@example.com` | Manage own venues and slots, view reservations for own venues, book/cancel |
| `USER` | `user@example.com` | Browse/search venues, book and cancel slots, view own bookings, notifications |

New accounts self-register at `/register` (page) or `POST /api/v1/auth/register` (API)
as `USER` or `OWNER`; `ADMIN` can never be self-assigned.

`DataSeeder` is idempotent and runs on boot outside the `test` profile. It ensures the
three demo accounts above, the sample venue **GreenField 5-a-Side Turf** owned by
`owner@example.com`, hourly slots for today/tomorrow, and one demo booking exist.

`sql/turf_desk_sample_data.sql` uses the same schema and seeds the same demo accounts
(`admin@example.com`, `owner@example.com`, `user@example.com`), plus `owner2@example.com`
through `owner25@example.com` and 25 sample venues across Maharashtra.

---

## 3. Quick start

**Prerequisites:** Java 17+, MySQL 8 running on `localhost:3306`.
Maven is optional - the project ships with the Maven wrapper (`mvnw` / `mvnw.cmd`).

1. **Optional: create the database and richer sample data:**
   ```bash
   mysql -u root -p < sql/turf_desk_sample_data.sql
   ```
   The app also creates the database (`createDatabaseIfNotExist=true`) and tables
   from `src/main/resources/schema.sql` automatically.
2. **Configure credentials** (defaults: `root` / `Bhavesh`, database `turf_desk_db`):
   ```bash
   # Windows PowerShell
   $env:DB_USERNAME="root"; $env:DB_PASSWORD="yourpassword"
   ```
   or edit `src/main/resources/application.properties`.
3. **Run:**
   ```bash
   # Windows
   mvnw.cmd spring-boot:run
   # macOS / Linux
   ./mvnw spring-boot:run
   ```
4. Open <http://localhost:8080> and log in with a demo account above.

### Configuration

| Property | Default | Purpose |
|---|---|---|
| `DB_USERNAME` / `DB_PASSWORD` | `root` / `Bhavesh` | MySQL credentials |
| `DB_URL` | `jdbc:mysql://localhost:3306/turf_desk_db?...` | Full JDBC URL |
| `JWT_SECRET` | dev-only value in `application.properties` | HS256 signing key (>=32 bytes) |
| `JWT_EXPIRATION_MS` | `86400000` (24 h) | Token lifetime |

---

## 4. Database design

```
users (1) ----< bookings >---- (1) time_slots (1) ----< venues (1) ----< users (owner)
users (1) ----< notifications
```

* `users` - id, name, email (unique), password_hash (BCrypt), role (`USER`/`OWNER`/`ADMIN`), created_at
* `venues` - id, owner_id -> users, name, type (`TURF` only), address, city, hourly_rate,
  description, is_active, created_at
* `time_slots` - id, venue_id -> venues (ON DELETE CASCADE), slot_date, start_time,
  end_time, price, unique `(venue_id, slot_date, start_time)`
* `bookings` - id, user_id -> users, slot_id -> time_slots, status (`CONFIRMED`/`CANCELLED`),
  `active_lock` generated column, created_at, cancelled_at
* `notifications` - id, user_id -> users, message, is_read, created_at, related_booking_id

### Double-booking prevention (the core business rule)

`active_lock` is a MySQL `STORED` generated column:

```sql
active_lock TINYINT AS (IF(status = 'CONFIRMED', 1, NULL)) STORED,
CONSTRAINT uq_active_slot_booking UNIQUE (slot_id, active_lock)
```

MySQL allows many `NULL`s in a unique index but only one `(slot_id, 1)`, so two active
bookings for one slot are impossible even under race conditions. `BookingService` also
takes a `PESSIMISTIC_WRITE` lock on the slot and maps the constraint violation to
`409 Conflict`. Cancelling sets `CANCELLED` -> `active_lock = NULL`, freeing the slot.

The DDL lives in `src/main/resources/schema.sql` (executed on startup) and is mirrored,
with sample data, in `sql/turf_desk_sample_data.sql`. Both restrict `venues.type` to
`TURF`, matching `VenueType.java`.

---

## 5. Security

Two `SecurityFilterChain`s in `SecurityConfig`:

* **`/api/**` - stateless JWT**
  * `POST /api/v1/auth/login` verifies credentials and returns an HS256 token.
  * `JwtAuthenticationFilter` reads `Authorization: Bearer <token>` and populates the
    `SecurityContext` on every request.
  * No session, no CSRF for API routes, JSON `401`/`403` errors.
* **JSP pages - session form login**
  * CSRF protected; hidden `_csrf` fields are rendered by the Spring form taglib.
  * The JWT filter also runs here, so a Bearer token can authenticate page requests.
  * Login redirects by role: `ADMIN` -> `/admin/venues`, `OWNER` -> `/owner/dashboard`,
    `USER` -> `/`.
  * Logout: `POST /logout`; JWT logout is client-side (discard the token).

JWT tokens carry `sub` (email), `uid`, `name`, `role` and expire after 24 h.
Passwords are BCrypt-hashed and never returned by the API.

### Access matrix

| Path | Public | USER | OWNER | ADMIN |
|---|---|---|---|---|
| `/`, `/venues/**`, `GET /api/v1/venues/**` | yes | yes | yes | yes |
| `/bookings/my`, `POST /bookings/book`, `/api/v1/bookings/**` | no | yes | yes | yes |
| `DELETE /api/v1/bookings/{id}` | no | no | no | yes |
| `/owner/**`, non-GET `/api/v1/venues/**` | no | no | own | yes |
| `/admin/**` | no | no | no | yes |

---

## 6. REST API

Base URL: `http://localhost:8080/api/v1`

| Method | Endpoint | Auth | Description |
|---|---|---|---|
| `POST` | `/auth/login` | public | `{email,password}` -> token + user profile |
| `POST` | `/auth/register` | public | Register `USER` or `OWNER`, returns a token (`201`) |
| `GET` | `/auth/me` | any token | Current user profile |
| `POST` | `/auth/logout` | any token | Client-side token discard message |
| `GET` | `/venues?type=&city=` | public | Search active venues |
| `GET` | `/venues/{id}` | public | Venue details |
| `POST` | `/venues` | OWNER/ADMIN | Create venue (`201`) |
| `PUT` | `/venues/{id}` | OWNER/ADMIN | Update venue |
| `DELETE` | `/venues/{id}` | OWNER/ADMIN | Delete venue (blocked if it has bookings) |
| `GET` | `/venues/{id}/slots?date=YYYY-MM-DD` | public | Slots with `available` flag |
| `POST` | `/venues/{id}/slots/generate` | OWNER/ADMIN | `{slotDate,startHour,endHour}` (`201`) |
| `POST` | `/bookings` | authenticated | `{slotId}` -> `201`, `409` if taken |
| `GET` | `/bookings/my` | authenticated | Own bookings |
| `GET` | `/bookings/{id}` | booker/owner/admin | Single booking |
| `PATCH` | `/bookings/{id}/cancel` | booker/owner/admin | Cancel booking |
| `DELETE` | `/bookings/{id}` | ADMIN | Hard delete booking (`204`) |

Errors use a consistent JSON shape:

```json
{ "status": 400, "error": "Validation Failed", "message": "Invalid request payload",
  "timestamp": "...", "fieldErrors": { "name": "Venue name is required" } }
```

### Postman

Import `docs/TurfDesk.postman_collection.json` and run it top-to-bottom. It logs in as
admin/user, stores JWTs in collection variables, exercises venue CRUD, slot generation,
booking (including the `409` double-booking case), cancellation, cleanup, and the
`401`/`403` security checks. The `Delete venue (admin)` request runs last in the
`6. Cleanup` folder so the venue remains available to the slots and bookings folders.

---

## 7. Web pages

| URL | Access | Purpose |
|---|---|---|
| `/` | public | Venue search (type + city) |
| `/venues/{id}?date=` | public | Hourly slots, book button |
| `/login`, `/register` | public | Session login / validated registration (USER or OWNER) |
| `/bookings/my` | authenticated | Own bookings, cancel |
| `/notifications` | authenticated | Notifications, unread count, mark read / read all |
| `/owner/dashboard` | OWNER/ADMIN | Own venues, slot generator, reservations |
| `/owner/venues/new`, `/owner/venues/{id}/edit` | OWNER/ADMIN | Validated venue form |
| `/admin/venues` | ADMIN | Venue list, filter, create/edit/delete/activate |
| `/admin/slots?venueId=&date=` | ADMIN | Slot list + create/edit/delete + bulk generate |
| `/admin/bookings` | ADMIN | All reservations, cancel |

---

## 8. Validation

Every form and API payload is validated server-side with Jakarta Bean Validation:

* `RegisterRequest` - `@NotBlank`, `@Email`, `@Size(min = 6)`, `@NotNull` role
* `VenueForm` / `CreateVenueRequest` - `@NotBlank`, `@Size`, `@NotNull`, `@DecimalMin("0.01")`
* `SlotForm` - `@NotNull`, `@FutureOrPresent`, `@Min(0)`, `@Max(24)`, `@DecimalMin`
* `GenerateSlotsRequest` - `@NotNull`, `@FutureOrPresent`, `@Min`/`@Max` hour bounds,
  validated with `@Valid` for the REST endpoint and both web bulk-generation forms
  (`AdminWebController` and `OwnerWebController`)
* `LoginRequest`, `CreateBookingRequest` - API equivalents

JSP forms are rendered with Spring's form tags, so field errors appear inline
(`<form:errors>` + `is-invalid` styling) and previously entered values are preserved.
Conversion failures (e.g. text in a price field) use the messages in
`src/main/resources/messages.properties`.

Additional business rules in the service layer:

* cannot create/generate slots or book/cancel on a past date;
* cannot book an inactive venue;
* cannot delete a venue that has bookings (deactivate instead);
* cannot delete a slot with booking history;
* cannot create two slots with the same start time for a venue/date;
* only the booker, the venue owner, or an admin may view/cancel a booking.

---

## 9. Notifications

* Booking a slot creates a confirmation notification for the booker.
* `NotificationScheduler` runs every minute and creates a reminder for confirmed bookings
  starting in ~30 minutes (idempotent per booking).
* `NotificationWebController` serves `/notifications`, `/notifications/{id}/read`, and
  `/notifications/read-all`.
* `GlobalModelAttributes` adds `unreadNotificationCount` to JSP views for the navbar badge.

---

## 10. Tests

```bash
mvnw.cmd test        # Windows
./mvnw test          # macOS/Linux
```

* `BookingServiceTest` (H2 in MySQL mode): successful booking -> duplicate booking
  rejected with `409`-mapping exception -> cancel -> re-book by another user; also checks
  confirmation notification belongs to the booking user.
* `JwtServiceTest`: subject + custom claims, expiry, rejection of tampered tokens,
  tokens signed with a different secret, expired tokens, wrong-user tokens.

---

## 11. Project structure

```
pom.xml
mvnw / mvnw.cmd / .mvn/wrapper
src/main/resources/schema.sql
src/main/resources/messages.properties
src/main/resources/application.properties
sql/turf_desk_sample_data.sql
docs/TurfDesk.postman_collection.json
docs/TurfDesk-Documentation.{md,html,pdf}
docs/TurfDesk-File-Reference.{md,html,pdf}
src/main/java/com/reservation
  config        SecurityConfig, CustomUserDetailsService, DataSeeder, NotificationScheduler
  security      JwtService, JwtAuthenticationFilter, RestAuthenticationEntryPoint,
                RestAccessDeniedHandler
  controller
    api         AuthRestController, VenueRestController, BookingRestController
    web         HomeController, AuthController, BookingWebController,
                OwnerWebController, AdminWebController, NotificationWebController,
                GlobalModelAttributes
  service       UserService, VenueService, TimeSlotService, BookingService, NotificationService
  repository    UserRepository, VenueRepository, TimeSlotRepository, BookingRepository,
                NotificationRepository
  entity        User, Venue, TimeSlot, Booking, Notification + Role, VenueType, BookingStatus
  dto           request/response DTOs, VenueForm, SlotForm, GenerateSlotsRequest
  exception     GlobalExceptionHandler + domain exceptions
src/main/webapp/WEB-INF/jsp
  admin/        venues, slots, slot-form, bookings
  includes/     header, footer
  index, venue-detail, login, register, my-bookings, owner-dashboard,
  notifications, venue-form
```
