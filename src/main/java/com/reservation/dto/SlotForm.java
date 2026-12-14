package com.reservation.dto;

import com.reservation.entity.TimeSlot;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Form-backing bean for creating/editing one hourly slot.
 */
public class SlotForm {

    private Long id;

    @NotNull(message = "Venue is required")
    private Long venueId;

    @NotNull(message = "Date is required")
    @FutureOrPresent(message = "Slot date cannot be in the past")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate slotDate;

    @NotNull(message = "Start hour is required")
    @Min(value = 0, message = "Start hour must be 0-23")
    @Max(value = 23, message = "Start hour must be 0-23")
    private Integer startHour;

    @NotNull(message = "End hour is required")
    @Min(value = 1, message = "End hour must be 1-24")
    @Max(value = 24, message = "End hour must be 1-24")
    private Integer endHour;

    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.01", message = "Price must be greater than 0")
    private BigDecimal price;

    public SlotForm() {
    }

    public static SlotForm from(TimeSlot slot) {
        SlotForm form = new SlotForm();
        form.setId(slot.getId());
        form.setVenueId(slot.getVenue().getId());
        form.setSlotDate(slot.getSlotDate());
        form.setStartHour(slot.getStartTime().getHour());
        form.setEndHour(toEndHour(slot.getEndTime()));
        form.setPrice(slot.getPrice());
        return form;
    }

    public static int toEndHour(LocalTime endTime) {
        if (endTime.equals(LocalTime.MIDNIGHT) || endTime.equals(LocalTime.of(23, 59))) {
            return 24;
        }
        return endTime.getHour();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getVenueId() {
        return venueId;
    }

    public void setVenueId(Long venueId) {
        this.venueId = venueId;
    }

    public LocalDate getSlotDate() {
        return slotDate;
    }

    public void setSlotDate(LocalDate slotDate) {
        this.slotDate = slotDate;
    }

    public Integer getStartHour() {
        return startHour;
    }

    public void setStartHour(Integer startHour) {
        this.startHour = startHour;
    }

    public Integer getEndHour() {
        return endHour;
    }

    public void setEndHour(Integer endHour) {
        this.endHour = endHour;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }
}
