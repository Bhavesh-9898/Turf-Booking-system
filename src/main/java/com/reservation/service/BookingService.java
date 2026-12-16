package com.reservation.service;

import com.reservation.dto.BookingResponse;
import com.reservation.entity.*;
import com.reservation.exception.BusinessRuleException;
import com.reservation.exception.ResourceNotFoundException;
import com.reservation.exception.SlotAlreadyBookedException;
import com.reservation.exception.UnauthorizedActionException;
import com.reservation.repository.BookingRepository;
import com.reservation.repository.TimeSlotRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final TimeSlotRepository timeSlotRepository;
    private final NotificationService notificationService;

    public BookingService(BookingRepository bookingRepository,
                          TimeSlotRepository timeSlotRepository,
                          NotificationService notificationService) {
        this.bookingRepository = bookingRepository;
        this.timeSlotRepository = timeSlotRepository;
        this.notificationService = notificationService;
    }

    @Transactional
    public BookingResponse bookSlot(Long slotId, User user) {
        TimeSlot slot = timeSlotRepository.findByIdWithLock(slotId)
            .orElseThrow(() -> new ResourceNotFoundException("Time slot not found with id: " + slotId));

        if (!slot.getVenue().isActive()) {
            throw new BusinessRuleException("This venue is currently inactive.");
        }
        if (LocalDateTime.of(slot.getSlotDate(), slot.getStartTime()).isBefore(LocalDateTime.now())) {
            throw new BusinessRuleException("Cannot book a time slot in the past.");
        }
        if (bookingRepository.existsBySlotIdAndStatus(slotId, BookingStatus.CONFIRMED)) {
            throw new SlotAlreadyBookedException("This hourly slot is already booked.");
        }

        try {
            Booking booking = new Booking(user, slot);
            Booking saved = bookingRepository.saveAndFlush(booking);
            String message = String.format(
                "Booking confirmed: %s on %s from %s to %s.",
                slot.getVenue().getName(),
                slot.getSlotDate(),
                slot.getStartTime(),
                slot.getEndTime()
            );
            notificationService.create(user, message, saved.getId());
            return BookingResponse.from(saved);
        } catch (DataIntegrityViolationException ex) {
            // Database unique constraint (uq_active_slot_booking) caught a concurrent double-booking
            throw new SlotAlreadyBookedException("This hourly slot was just booked by another user.");
        }
    }

    @Transactional
    public BookingResponse cancelBooking(Long bookingId, User actor) {
        Booking booking = bookingRepository.findByIdWithDetails(bookingId)
            .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id: " + bookingId));

        assertCanCancel(booking, actor);

        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new BusinessRuleException("Booking is already cancelled.");
        }
        if (booking.getSlot().getSlotDate().isBefore(LocalDate.now())) {
            throw new BusinessRuleException("Cannot cancel a past booking.");
        }

        booking.setStatus(BookingStatus.CANCELLED);
        booking.setCancelledAt(Instant.now());
        return BookingResponse.from(bookingRepository.save(booking));
    }

    @Transactional(readOnly = true)
    public BookingResponse getBooking(Long bookingId, User actor) {
        Booking booking = bookingRepository.findByIdWithDetails(bookingId)
            .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id: " + bookingId));
        if (!canView(booking, actor)) {
            throw new UnauthorizedActionException("You are not authorized to view this booking.");
        }
        return BookingResponse.from(booking);
    }

    @Transactional
    public void deleteBooking(Long bookingId, User actor) {
        Booking booking = bookingRepository.findByIdWithDetails(bookingId)
            .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id: " + bookingId));
        if (actor.getRole() != Role.ADMIN) {
            throw new UnauthorizedActionException("Only an administrator can delete bookings.");
        }
        bookingRepository.delete(booking);
    }

    @Transactional(readOnly = true)
    public List<BookingResponse> getUserBookings(Long userId) {
        return bookingRepository.findByUserIdWithDetails(userId)
            .stream()
            .map(BookingResponse::from)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<BookingResponse> getOwnerBookings(Long ownerId) {
        return bookingRepository.findByOwnerIdWithDetails(ownerId)
            .stream()
            .map(BookingResponse::from)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<BookingResponse> getAllBookings() {
        return bookingRepository.findAllWithDetails()
            .stream()
            .map(BookingResponse::from)
            .toList();
    }

    private void assertCanCancel(Booking booking, User actor) {
        if (!canView(booking, actor)) {
            throw new UnauthorizedActionException("You are not authorized to cancel this booking.");
        }
    }

    private boolean canView(Booking booking, User actor) {
        boolean isBooker = booking.getUser().getId().equals(actor.getId());
        boolean isVenueOwner = booking.getSlot().getVenue().getOwner().getId().equals(actor.getId());
        return isBooker || isVenueOwner || actor.getRole() == Role.ADMIN;
    }
}