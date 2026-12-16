package com.reservation;

import com.reservation.dto.BookingResponse;
import com.reservation.entity.*;
import com.reservation.exception.SlotAlreadyBookedException;
import com.reservation.repository.NotificationRepository;
import com.reservation.repository.TimeSlotRepository;
import com.reservation.repository.UserRepository;
import com.reservation.repository.VenueRepository;
import com.reservation.service.BookingService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class BookingServiceTest {

    @Autowired private BookingService bookingService;
    @Autowired private UserRepository userRepository;
    @Autowired private VenueRepository venueRepository;
    @Autowired private TimeSlotRepository timeSlotRepository;
    @Autowired private NotificationRepository notificationRepository;

    @Test
    void shouldPreventDoubleBookingAndAllowRebookAfterCancel() {
        User owner = userRepository.save(new User("Owner", "o@test.com", "hash", Role.OWNER));
        User user1 = userRepository.save(new User("User1", "u1@test.com", "hash", Role.USER));
        User user2 = userRepository.save(new User("User2", "u2@test.com", "hash", Role.USER));

        Venue venue = new Venue();
        venue.setOwner(owner);
        venue.setName("Test Turf");
        venue.setType(VenueType.TURF);
        venue.setAddress("123 Street");
        venue.setCity("Pune");
        venue.setHourlyRate(new BigDecimal("1000.00"));
        venue = venueRepository.save(venue);

        TimeSlot slot = timeSlotRepository.save(new TimeSlot(
            venue,
            LocalDate.now().plusDays(1),
            LocalTime.of(10, 0),
            LocalTime.of(11, 0),
            new BigDecimal("1000.00")
        ));

        // 1. User 1 books successfully
        BookingResponse booking1 = bookingService.bookSlot(slot.getId(), user1);
        assertEquals(BookingStatus.CONFIRMED, booking1.status());

        // Confirmation notification must go to the booking user, not the venue owner
        var user1Notifications = notificationRepository.findByUserOrderByCreatedAtDesc(user1);
        assertEquals(1, user1Notifications.size());
        assertEquals(booking1.id(), user1Notifications.get(0).getRelatedBookingId());
        assertTrue(notificationRepository.findByUserOrderByCreatedAtDesc(owner).isEmpty());

        // 2. User 2 attempts to book the same slot -> throws SlotAlreadyBookedException
        assertThrows(SlotAlreadyBookedException.class, () -> bookingService.bookSlot(slot.getId(), user2));

        // 3. User 1 cancels
        BookingResponse cancelled = bookingService.cancelBooking(booking1.id(), user1);
        assertEquals(BookingStatus.CANCELLED, cancelled.status());

        // 4. User 2 can now book the freed slot
        BookingResponse booking2 = bookingService.bookSlot(slot.getId(), user2);
        assertEquals(BookingStatus.CONFIRMED, booking2.status());
    }
}