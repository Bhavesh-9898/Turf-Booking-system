package com.reservation.dto;

import com.reservation.entity.TimeSlot;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

public record TimeSlotResponse(
    Long id,
    Long venueId,
    LocalDate slotDate,
    LocalTime startTime,
    LocalTime endTime,
    BigDecimal price,
    boolean available
) {
    public static TimeSlotResponse from(TimeSlot slot, boolean available) {
        return new TimeSlotResponse(
            slot.getId(),
            slot.getVenue().getId(),
            slot.getSlotDate(),
            slot.getStartTime(),
            slot.getEndTime(),
            slot.getPrice(),
            available
        );
    }
}
