package com.reservation.dto;

import com.reservation.entity.Venue;
import com.reservation.entity.VenueType;
import java.math.BigDecimal;

public record VenueResponse(
    Long id,
    String name,
    VenueType type,
    String typeLabel,
    String address,
    String city,
    BigDecimal hourlyRate,
    String description,
    String ownerName,
    boolean active
) {
    public static VenueResponse from(Venue venue) {
        return new VenueResponse(
            venue.getId(),
            venue.getName(),
            venue.getType(),
            venue.getType().getDisplayName(),
            venue.getAddress(),
            venue.getCity(),
            venue.getHourlyRate(),
            venue.getDescription(),
            venue.getOwner().getName(),
            venue.isActive()
        );
    }
}
