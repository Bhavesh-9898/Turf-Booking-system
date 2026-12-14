package com.reservation.dto;

import com.reservation.entity.VenueType;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record CreateVenueRequest(
    @NotBlank(message = "Venue name is required")
    @Size(max = 150)
    String name,

    @NotNull(message = "Venue type is required")
    VenueType type,

    @NotBlank(message = "Address is required")
    @Size(max = 255)
    String address,

    @NotBlank(message = "City is required")
    @Size(max = 100)
    String city,

    @NotNull(message = "Hourly rate is required")
    @DecimalMin(value = "0.01", message = "Hourly rate must be greater than 0")
    BigDecimal hourlyRate,

    String description
) {}
