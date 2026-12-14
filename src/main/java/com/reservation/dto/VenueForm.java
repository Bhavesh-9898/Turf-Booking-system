package com.reservation.dto;

import com.reservation.entity.Venue;
import com.reservation.entity.VenueType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * Form-backing bean used by the venue create/edit pages (admin and owner).
 */
public class VenueForm {

    private Long id;

    @NotBlank(message = "Venue name is required")
    @Size(max = 150, message = "Venue name must be at most 150 characters")
    private String name;

    @NotNull(message = "Venue type is required")
    private VenueType type;

    @NotBlank(message = "Address is required")
    @Size(max = 255, message = "Address must be at most 255 characters")
    private String address;

    @NotBlank(message = "City is required")
    @Size(max = 100, message = "City must be at most 100 characters")
    private String city;

    @NotNull(message = "Hourly rate is required")
    @DecimalMin(value = "0.01", message = "Hourly rate must be greater than 0")
    private BigDecimal hourlyRate;

    @Size(max = 2000, message = "Description must be at most 2000 characters")
    private String description;

    private boolean active = true;

    public VenueForm() {
    }

    public static VenueForm from(Venue venue) {
        VenueForm form = new VenueForm();
        form.setId(venue.getId());
        form.setName(venue.getName());
        form.setType(venue.getType());
        form.setAddress(venue.getAddress());
        form.setCity(venue.getCity());
        form.setHourlyRate(venue.getHourlyRate());
        form.setDescription(venue.getDescription());
        form.setActive(venue.isActive());
        return form;
    }

    public CreateVenueRequest toCreateRequest() {
        return new CreateVenueRequest(name, type, address, city, hourlyRate, description);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public VenueType getType() {
        return type;
    }

    public void setType(VenueType type) {
        this.type = type;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public BigDecimal getHourlyRate() {
        return hourlyRate;
    }

    public void setHourlyRate(BigDecimal hourlyRate) {
        this.hourlyRate = hourlyRate;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
