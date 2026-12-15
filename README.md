# Turf Reservation System

Hourly slot reservation web application **and** REST API for local sports turfs,
built with **Spring Boot 3.3 (Maven)**, **Spring MVC + JSP/JSTL + Bootstrap 5**,
**Spring Data JPA**, **Spring Security with JWT**, and **MySQL 8**.

---

## 1. Rubric checklist

| Requirement | Implementation |
|---|---|
| Spring Boot 3 + Maven | `pom.xml` (3.3.5, `war`), `mvnw` wrapper |
| JSP or Thymeleaf view | 14 JSPs under `src/main/webapp/WEB-INF/jsp` |
| MySQL + Spring Data JPA | 6 entities / 6 repositories, MySQL 8, `schema.sql` |
| Spring Security **with JWT** | `JwtService`, `JwtAuthenticationFilter`, `/api/v1/auth/login`, HS256 Bearer tokens |
| 2+ roles: Admin and User | `ADMIN`, `USER`, plus `OWNER` (venue owner) — now separate entities |
| 3–4 tables, one-to-many | `users` → `bookings`; `owners` → `venues` → `time_slots` → `bookings` (bidirectional `@OneToMany`/`@ManyToOne`) |
| Business rule | No double-booking, enforced at service **and** database level; no deleting venues/slots with bookings; past slots can't be booked/cancelled |
| Sign up, login, logout | `/register` (User), `/register/owner` (Owner), `/login`, `POST /logout` (web) and `/api/v1/auth/*` (JWT) |
| Admin add/edit/delete/list main data | `/admin/venues` full CRUD, `/admin/slots` full CRUD, `/admin/bookings` list/cancel |
| User views/searches + main action | `/`, `/venues/{id}?date=`, book a slot |
| User sees own records | `/bookings/my`, `GET /api/v1/bookings/my` |
| Full CRUD for 2 entities via JSP | Venues and TimeSlots (admin pages; owners get the same for their own venues) |
| REST API for 1 entity, Postman | Full venue CRUD + slots + bookings; collection: `docs/TurfDesk.postman_collection.json` |
| controller → service → repository | All flows follow this layering |
| `@Valid` + `@NotBlank/@Email/@Size/@Min` | DTOs/forms + form error rendering with `<form:errors>` |
| Passwords with BCrypt | `BCryptPasswordEncoder` |
| JWT checked on every request | `JwtAuthenticationFilter` runs in both security chains |
| Admin pages blocked for users | `/admin/**` requires `ROLE_ADMIN` (403 for users) |

---

## 2. Roles and demo accounts

All demo passwords are `password123`.

| Entity | Email | Can do |
|---|---|---|
| `Admin` | `admin@example.com` | Everything: venue/slot CRUD, all bookings, owner pages |
| `Owner` | `owner@example.com` | CRUD on own venues, generate slots, see reservations |
| `User` | `user@example.com` | Browse/search venues, book and cancel slots, see own bookings |

New accounts can self-register as `User` (`/register`) or `Owner` (`/register/owner`) (never `Admin`).

---

## 3. Quick start

**Prerequisites:** Java 17+, MySQL 8 running on `localhost:3306`.
Maven is optional — the project ships with the Maven wrapper (`mvnw` / `mvnw.cmd`).

1. **Create the database and sample data** (optional — the app also creates it):
   ```bash
   mysql -u root -p < sql/turf_desk_sample_data.sql
   ```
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
4. Open <http://localhost:8080> and log in with one of the demo accounts above.

`DataSeeder` is idempotent: on every boot it ensures the three demo accounts, the sample venue, hourly slots for today/tomorrow and one demo booking exist. It is disabled under the `test` profile.

### Configuration

| Property | Default | Purpose |
|---|---|---|
| `DB_USERNAME` / `DB_PASSWORD` | `root` / `Bhavesh` | MySQL credentials |
| `DB_URL` | `jdbc:mysql://localhost:3306/turf_desk_db?...` | Full JDBC URL (override for a different DB name/host) |
| `JWT_SECRET` | dev-only value in `application.properties` | HS256 signing key (≥32 bytes) |
| `JWT_EXPIRATION_MS` | `86400000` (24 h) | Token lifetime |

---

## 4. Database design

```
users (1) ──< bookings >── (1) time_slots (1) ──< venues (1) ──< owners
admins (separate table, no direct relations)
```

* `users` — id, name, email (unique), password_hash (BCrypt), created_at
* `owners` — id, name, email (unique), password_hash (BCrypt), created_at
* `admins` — id, name, email (unique), password_hash (BCrypt), created_at
* `venues` — id, owner_id → owners, name, type (`TURF` only), address, city,
  hourly_rate, description, is_active, created_at
* `time_slots` — id, venue_id → venues (ON DELETE CASCADE), slot_date, start_time,
  end_time, price, unique `(venue_id, slot_date, start_time)`
* `bookings` — id, user_id → users, slot_id → time_slots, status
  (`CONFIRMED`/`CANCELLED`), `active_lock` **generated column**, created_at, cancelled_at

### Double-booking prevention (the core business rule)

`active_lock` is a MySQL `STORED` generated column:

```sql
active_lock TINYINT AS (IF(status = 'CONFIRMED', 1, NULL)) STORED,
CONSTRAINT uq_active_slot_booking UNIQUE (slot_id, active_lock)
```

MySQL allows many `NULL`s in a unique index but only one `(slot_id, 1)`, so two active
bookings for one slot are impossible even under race conditions. `BookingService` also
takes a `PESSIMISTIC_WRITE` lock on the slot and maps the constraint violation to
`409 Conflict`. Cancelling sets `CANCELLED` → `active_lock = NULL`, which frees the slot
for re-booking.

The DDL lives in `src/main/resources/schema.sql` (executed by Spring on startup) and is
mirrored, with sample data, in `sql/turf_desk_sample_data.sql`.

---

## 5. Security

Two `SecurityFilterChain`s:

* **`/api/**` — stateless JWT**
  * `POST /api/v1/auth/login` verifies credentials and returns an HS256 token.
  * `JwtAuthenticationFilter` reads `Authorization: Bearer <token>` and populates the
    `SecurityContext` on every request.
  * No session, no CSRF, JSON `401`/`403` errors.
* **JSP pages — session form login**
  * CSRF protected; hidden `_csrf` fields are rendered by the Spring form taglib.
  * The JWT filter also runs here, so a Bearer token authenticates page requests
    (handy for demos/tests).
  * Login redirects by role: ADMIN → `/admin/venues`, OWNER → `/owner/dashboard`,
    USER → `/`.
  * Logout: `POST /logout`; JWT logout is client-side (discard the token).

JWT tokens carry `sub` (email), `uid`, `name`, `type` (USER/OWNER/ADMIN) and expire after 24 h.
Passwords are BCrypt-hashed and never returned by the API.

### Access matrix

| Path | Public | USER | OWNER | ADMIN |
|---|---|---|---|---|
| `/`, `/venues/**`, `GET /api/v1/venues/**` | ✅ | ✅ | ✅ | ✅ |
| `/bookings/my`, `POST /bookings/book`, `/api/v1/bookings/**` | ❌ | ✅ | ✅ | ✅ |
| `DELETE /api/v1/bookings/{id}` | ❌ | ❌ | ❌ | ✅ |
| `/owner/**`, `POST/PUT/DELETE /api/v1/venues/**` | ❌ | ❌ | ✅ (own) | ✅ |
| `/admin/**` | ❌ | ❌ | ❌ | ✅ |

---

## 6. REST API

Base URL: `http://localhost:8080/api/v1`

| Method | Endpoint | Auth | Description |
|---|---|---|---|
| `POST` | `/auth/login` | public | `{email,password}` → `{token, tokenType, expiresInSeconds, user}` |
| `POST` | `/auth/register/user` | public | Register USER, returns a token |
| `POST` | `/auth/register/owner` | public | Register OWNER, returns a token |
| `GET` | `/auth/me` | any token | Current user profile |
| `POST` | `/auth/logout` | any token | Client-side token discard |
| `GET` | `/venues?type=&city=` | public | Search active venues |
| `GET` | `/venues/{id}` | public | Venue details |
| `POST` | `/venues` | OWNER/ADMIN | Create venue → `201` |
| `PUT` | `/venues/{id}` | OWNER/ADMIN | Update venue |
| `DELETE` | `/venues/{id}` | OWNER/ADMIN | Delete venue (blocked if it has bookings) |
| `GET` | `/venues/{id}/slots?date=YYYY-MM-DD` | public | Slots with `available` flag |
| `POST` | `/venues/{id}/slots/generate` | OWNER/ADMIN | `{slotDate,startHour,endHour}` → `201` |
| `POST` | `/bookings` | authenticated | `{slotId}` → `201`, `409` if taken |
| `GET` | `/bookings/my` | authenticated | Own bookings |
| `GET` | `/bookings/{id}` | owner/booker/admin | Single booking |
| `PATCH` | `/bookings/{id}/cancel` | owner/booker/admin | Cancel |
| `DELETE` | `/bookings/{id}` | ADMIN | Hard delete |

Errors use a consistent JSON shape:

```json
{ "status": 400, "error": "Validation Failed", "message": "Invalid request payload",
  "timestamp": "...", "fieldErrors": { "name": "Venue name is required" } }
```

### curl example

```bash
# 1. Get a token (user)
TOKEN=$(curl -s -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"user@example.com","password":"password123"}' | jq -r .token)

# 2. Create a venue (owner token)
OWNER_TOKEN=$(curl -s -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"owner@example.com","password":"password123"}' | jq -r .token)
curl -s -X POST http://localhost:8080/api/v1/venues \
  -H "Authorization: Bearer $OWNER_TOKEN" -H "Content-Type: application/json" \
  -d '{"name":"Demo Arena","type":"TURF","address":"1 Test Rd","city":"Pune","hourlyRate":900}'

# 3. List venues
curl -s http://localhost:8080/api/v1/venues?city=Pune
```

### Postman

Import `docs/TurfDesk.postman_collection.json` and run the folders top-to-bottom. It logs
in as admin and user, stores the JWTs in collection variables, exercises venue CRUD,
slot generation, booking (including the `409` double-booking case), cancellation,
cleanup, and the `401`/`403` security checks.

---

## 7. Web pages

| URL | Access | Purpose |
|---|---|---|
| `/` | public | Venue search (type + city) |
| `/venues/{id}?date=` | public | Hourly slots, book button |
| `/login`, `/register` | public | Session login / validated player registration form |
| `/register/owner` | public | Owner registration form |
| `/bookings/my` | USER+ | Own bookings, cancel |
| `/owner/dashboard` | OWNER/ADMIN | Own venues, slot generator, reservations |
| `/owner/venues/new`, `/owner/venues/{id}/edit` | OWNER/ADMIN | Validated venue form (create/edit) |
| `/admin/venues` | ADMIN | Venue list, filter, create/edit/delete/activate |
| `/admin/slots?venueId=&date=` | ADMIN | Slot list + create/edit/delete + bulk generate |
| `/admin/bookings` | ADMIN | All reservations, cancel |

---

## 8. Validation

Every form and API payload is validated server-side with Jakarta Bean Validation:

* `RegisterRequest` — `@NotBlank`, `@Email`, `@Size(min = 6)`
* `VenueForm` — `@NotBlank`, `@Size`, `@NotNull`, `@DecimalMin("0.01")`
* `SlotForm` — `@NotNull`, `@FutureOrPresent`, `@Min(0)`, `@Max(24)`, `@DecimalMin`
* `CreateVenueRequest` / `GenerateSlotsRequest` / `LoginRequest` / `CreateBookingRequest` — API equivalents

JSP forms are rendered with Spring's form tags, so field errors appear inline
(`<form:errors>` + `is-invalid` styling) and previously entered values are preserved.
Conversion failures (e.g. text in a price field) use the messages in
`src/main/resources/messages.properties`.

Additional business rules in the service layer:

* cannot book/cancel a past slot;
* cannot book an inactive venue;
* cannot delete a venue that has bookings (deactivate instead);
* cannot delete a slot with booking history;
* cannot create two slots with the same start time for a venue/date;
* only the booker, the venue owner or an admin may cancel/view a booking.

---

## 9. Tests

```bash
mvnw.cmd test        # Windows
./mvnw test          # macOS/Linux
```

`BookingServiceTest` (H2 in MySQL mode) covers: successful booking → duplicate booking
rejected with `409`-mapping exception → cancel → re-book by another user.

`JwtServiceTest` covers JWT issuing/parsing: subject + custom claims, expiry, rejection of
tampered tokens, tokens signed with a different secret, expired tokens, and tokens used
against the wrong user.

---

## 10. Project structure

```
pom.xml
mvnw / mvnw.cmd / .mvn/wrapper
schema.sql (src/main/resources)
messages.properties
sql/turf_desk_sample_data.sql
docs/TurfDesk.postman_collection.json
src/main/java/com/reservation
├── config        SecurityConfig, CustomUserDetailsService, DataSeeder
├── security      JwtService, JwtAuthenticationFilter, RestAuthenticationEntryPoint,
│                 RestAccessDeniedHandler
├── controller
│   ├── api       AuthRestController, VenueRestController, BookingRestController
│   └── web       HomeController, AuthController, BookingWebController,
│                 OwnerWebController, AdminWebController
├── service       UserService, OwnerService, AdminService, VenueService, TimeSlotService, BookingService
├── repository    User/Owner/Admin/Venue/TimeSlot/Booking repositories
├── entity        User, Owner, Admin, Venue, TimeSlot, Booking + enums
├── dto           request/response records, VenueForm, SlotForm
└── exception     GlobalExceptionHandler + domain exceptions
src/main/webapp/WEB-INF/jsp
├── admin/        venues, venue-form, slots, slot-form, bookings
├── includes/     header, footer
└── index, venue-detail, login, register, register-owner, my-bookings, owner-dashboard, venue-form
```