package com.reservation.config;

import com.reservation.entity.Booking;
import com.reservation.entity.Notification;
import com.reservation.entity.User;
import com.reservation.repository.BookingRepository;
import com.reservation.repository.NotificationRepository;
import com.reservation.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Runs every minute to check for bookings starting in ~30 minutes
 * and creates "arrive 15 minutes early" notifications.
 */
@Component
@EnableScheduling
public class NotificationScheduler {

    private static final Logger log = LoggerFactory.getLogger(NotificationScheduler.class);

    private final BookingRepository bookingRepository;
    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    public NotificationScheduler(BookingRepository bookingRepository,
            NotificationRepository notificationRepository,
            UserRepository userRepository) {
        this.bookingRepository = bookingRepository;
        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
    }

    /**
     * Runs every minute. Finds confirmed bookings where the slot starts
     * between 29 and 31 minutes from now, and creates a notification
     * if one doesn't already exist.
     */
    @Scheduled(fixedRate = 60_000) // every 60 seconds
    @Transactional
    public void sendUpcomingBookingReminders() {
        Instant now = Instant.now();
        LocalDateTime nowLocal = LocalDateTime.ofInstant(now, ZoneId.systemDefault());

        // Window: 29 to 31 minutes from now (to catch the ~30 min mark)
        LocalDateTime windowStart = nowLocal.plusMinutes(29);
        LocalDateTime windowEnd = nowLocal.plusMinutes(31);

        LocalDate startDate = windowStart.toLocalDate();
        LocalDate endDate = windowEnd.toLocalDate();
        LocalTime startTime = windowStart.toLocalTime();
        LocalTime endTime = windowEnd.toLocalTime();

        // Find confirmed bookings in the time window
        List<Booking> upcomingBookings = bookingRepository.findConfirmedBookingsInTimeWindow(
                startDate, endDate, startTime, endTime);

        if (upcomingBookings.isEmpty()) {
            return;
        }

        // Get IDs of bookings that already have a notification sent
        Set<Long> notifiedBookingIds = notificationRepository.findRelatedBookingIds(
                upcomingBookings.stream().map(Booking::getId).collect(Collectors.toSet()));

        int created = 0;
        for (Booking booking : upcomingBookings) {
            if (notifiedBookingIds.contains(booking.getId())) {
                continue; // already notified
            }

            User user = booking.getUser();
            LocalDateTime slotStart = LocalDateTime.of(
                    booking.getSlot().getSlotDate(),
                    booking.getSlot().getStartTime());

            String message = String.format(
                    "Reminder: Your booking at %s starts at %s. Please arrive 15 minutes early (by %s) for check-in.",
                    booking.getSlot().getVenue().getName(),
                    slotStart.toLocalTime(),
                    slotStart.minusMinutes(15).toLocalTime());

            notificationRepository.save(new Notification(user, message, booking.getId()));
            created++;
        }

        if (created > 0) {
            log.info("Created {} upcoming booking reminder notifications", created);
        }
    }
}