package com.reservation.entity;

public enum VenueType {
    TURF("Sports Turf");

    private final String displayName;

    VenueType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}