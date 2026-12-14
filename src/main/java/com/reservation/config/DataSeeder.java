package com.reservation.config;

import com.reservation.entity.Booking;
import com.reservation.entity.Role;
import com.reservation.entity.TimeSlot;
import com.reservation.entity.User;
import com.reservation.entity.Venue;
import com.reservation.entity.VenueType;
import com.reservation.repository.BookingRepository;
import com.reservation.repository.TimeSlotRepository;
import com.reservation.repository.UserRepository;
import com.reservation.repository.VenueRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * Seeds demo accounts, venues, slots and one booking.
 * Every step is idempotent so it is safe to run on an existing database.
 */
@Component
@Profile("!test")
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final VenueRepository venueRepository;
    private final TimeSlotRepository timeSlotRepository;
    private final BookingRepository bookingRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(UserRepository userRepository,
                      VenueRepository venueRepository,
                      TimeSlotRepository timeSlotRepository,
                      BookingRepository bookingRepository,
                      PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.venueRepository = venueRepository;
        this.timeSlotRepository = timeSlotRepository;
        this.bookingRepository = bookingRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        User admin = ensureUser("Site Admin", "admin@example.com", Role.ADMIN);
        User owner = ensureUser("Alex Owner", "owner@example.com", Role.OWNER);
        User player = ensureUser("Sam Player", "user@example.com", Role.USER);

        Venue turf = ensureVenue(owner,
            "GreenField 5-a-Side Turf",
            VenueType.TURF,
            "42 Sports Complex Road, Baner",
            "Pune",
            new BigDecimal("1200.00"),
            "FIFA-grade artificial grass with floodlights and drinking water.");

        Venue cafe = ensureVenue(owner,
            "QuietBean Study & Co-Work Desk",
            VenueType.COWORKING_DESK,
            "18 MG Road, Indiranagar",
            "Bengaluru",
            new BigDecimal("250.00"),
            "High-speed fiber Wi-Fi, power outlets at every desk, and complimentary coffee.");

        LocalDate today = LocalDate.now();
        LocalDate tomorrow = today.plusDays(1);
        for (LocalDate date : new LocalDate[]{today, tomorrow}) {
            for (int hour = 8; hour < 20; hour++) {
                ensureSlot(turf, date, hour);
                ensureSlot(cafe, date, hour);
            }
        }

        if (bookingRepository.count() == 0) {
            List<TimeSlot> tomorrowSlots = timeSlotRepository
                .findByVenueIdAndSlotDateOrderByStartTimeAsc(turf.getId(), tomorrow);
            if (!tomorrowSlots.isEmpty()) {
                bookingRepository.save(new Booking(player, tomorrowSlots.get(0)));
            }
        }
    }

    private User ensureUser(String name, String email, Role role) {
        return userRepository.findByEmailIgnoreCase(email)
            .orElseGet(() -> userRepository.save(
                new User(name, email, passwordEncoder.encode("password123"), role)));
    }

    private Venue ensureVenue(User owner, String name, VenueType type, String address,
                              String city, BigDecimal hourlyRate, String description) {
        List<Venue> ownerVenues = venueRepository.findByOwnerIdOrderByCreatedAtDesc(owner.getId());
        return ownerVenues.stream()
            .filter(v -> v.getName().equalsIgnoreCase(name))
            .findFirst()
            .orElseGet(() -> {
                Venue venue = new Venue();
                venue.setOwner(owner);
                venue.setName(name);
                venue.setType(type);
                venue.setAddress(address);
                venue.setCity(city);
                venue.setHourlyRate(hourlyRate);
                venue.setDescription(description);
                venue.setActive(true);
                return venueRepository.save(venue);
            });
    }

    private void ensureSlot(Venue venue, LocalDate date, int hour) {
        LocalTime start = LocalTime.of(hour, 0);
        if (!timeSlotRepository.existsByVenueIdAndSlotDateAndStartTime(venue.getId(), date, start)) {
            LocalTime end = (hour == 23) ? LocalTime.of(23, 59) : LocalTime.of(hour + 1, 0);
            timeSlotRepository.save(new TimeSlot(venue, date, start, end, venue.getHourlyRate()));
        }
    }
}
