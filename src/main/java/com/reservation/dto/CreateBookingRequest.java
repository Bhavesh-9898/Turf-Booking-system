package com.reservation.dto;

import jakarta.validation.constraints.NotNull;

public record CreateBookingRequest(
    @NotNull(message = "slotId is required")
    Long slotId
) {}
