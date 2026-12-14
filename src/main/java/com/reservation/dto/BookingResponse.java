package com.reservation.dto;

import com.reservation.entity.Booking;
import com.reservation.entity.BookingStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;

public record BookingResponse(
    Long id,
    Long slotId,
    Long venueId,
    String venueName,
    String venueCity,
    String userName,
    LocalDate slotDate,
    LocalTime startTime,
    LocalTime endTime,
    BigDecimal price,
    BookingStatus status,
    Instant createdAt,
    Instant cancelledAt
) {
    public static BookingResponse from(Booking booking) {
        return new BookingResponse(
            booking.getId(),
            booking.getSlot().getId(),
            booking.getSlot().getVenue().getId(),
            booking.getSlot().getVenue().getName(),
            booking.getSlot().getVenue().getCity(),
            booking.getUser().getName(),
            booking.getSlot().getSlotDate(),
            booking.getSlot().getStartTime(),
            booking.getSlot().getEndTime(),
            booking.getSlot().getPrice(),
            booking.getStatus(),
            booking.getCreatedAt(),
            booking.getCancelledAt()
        );
    }
}
