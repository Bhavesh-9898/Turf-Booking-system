package com.reservation.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record GenerateSlotsRequest(
    @NotNull(message = "Date is required")
    @FutureOrPresent(message = "Slot date cannot be in the past")
    LocalDate slotDate,

    @Min(value = 0, message = "Start hour must be 0-23")
    @Max(value = 23, message = "Start hour must be 0-23")
    int startHour,

    @Min(value = 1, message = "End hour must be 1-24")
    @Max(value = 24, message = "End hour must be 1-24")
    int endHour
) {}
