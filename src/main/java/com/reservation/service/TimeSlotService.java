package com.reservation.service;

import com.reservation.dto.GenerateSlotsRequest;
import com.reservation.dto.TimeSlotResponse;
import com.reservation.entity.TimeSlot;
import com.reservation.entity.User;
import com.reservation.entity.Venue;
import com.reservation.exception.BusinessRuleException;
import com.reservation.exception.ResourceNotFoundException;
import com.reservation.repository.BookingRepository;
import com.reservation.repository.TimeSlotRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Service
public class TimeSlotService {

    private final TimeSlotRepository timeSlotRepository;
    private final BookingRepository bookingRepository;
    private final VenueService venueService;

    public TimeSlotService(TimeSlotRepository timeSlotRepository,
                           BookingRepository bookingRepository,
                           VenueService venueService) {
        this.timeSlotRepository = timeSlotRepository;
        this.bookingRepository = bookingRepository;
        this.venueService = venueService;
    }

    @Transactional(readOnly = true)
    public List<TimeSlotResponse> getSlotsForDate(Long venueId, LocalDate date) {
        venueService.getVenueEntity(venueId); // verify venue exists
        List<TimeSlot> slots = timeSlotRepository.findByVenueIdAndSlotDateOrderByStartTimeAsc(venueId, date);
        Set<Long> bookedSlotIds = bookingRepository.findConfirmedSlotIds(venueId, date);

        return slots.stream()
            .map(slot -> TimeSlotResponse.from(slot, !bookedSlotIds.contains(slot.getId())))
            .toList();
    }

    @Transactional(readOnly = true)
    public TimeSlot getSlotEntity(Long slotId) {
        return timeSlotRepository.findByIdWithVenue(slotId)
            .orElseThrow(() -> new ResourceNotFoundException("Time slot not found with id: " + slotId));
    }

    @Transactional
    public List<TimeSlotResponse> generateHourlySlots(Long venueId, GenerateSlotsRequest request, User actor) {
        Venue venue = venueService.getVenueEntity(venueId);
        venueService.assertCanManage(venue, actor);
        if (request.slotDate() == null) {
            throw new BusinessRuleException("Slot date is required.");
        }
        if (request.slotDate().isBefore(LocalDate.now())) {
            throw new BusinessRuleException("Cannot generate slots on a past date.");
        }
        validateHours(request.startHour(), request.endHour());

        List<TimeSlot> created = new ArrayList<>();
        for (int hour = request.startHour(); hour < request.endHour(); hour++) {
            LocalTime start = LocalTime.of(hour, 0);
            if (!timeSlotRepository.existsByVenueIdAndSlotDateAndStartTime(venueId, request.slotDate(), start)) {
                TimeSlot slot = new TimeSlot(venue, request.slotDate(), start,
                    endTimeFor(hour + 1), venue.getHourlyRate());
                created.add(timeSlotRepository.save(slot));
            }
        }
        return created.stream()
            .map(slot -> TimeSlotResponse.from(slot, true))
            .toList();
    }

    @Transactional
    public TimeSlotResponse createSlot(Long venueId, LocalDate date, int startHour, int endHour,
                                       BigDecimal price, User actor) {
        Venue venue = venueService.getVenueEntity(venueId);
        venueService.assertCanManage(venue, actor);
        validateHours(startHour, endHour);
        if (date.isBefore(LocalDate.now())) {
            throw new BusinessRuleException("Cannot create a slot on a past date.");
        }

        LocalTime start = LocalTime.of(startHour, 0);
        if (timeSlotRepository.existsByVenueIdAndSlotDateAndStartTime(venueId, date, start)) {
            throw new BusinessRuleException("A slot already exists at " + start + " on " + date + ".");
        }

        TimeSlot slot = new TimeSlot(venue, date, start, endTimeFor(endHour),
            price != null ? price : venue.getHourlyRate());
        return TimeSlotResponse.from(timeSlotRepository.save(slot), true);
    }

    @Transactional
    public TimeSlotResponse updateSlot(Long slotId, Long venueId, LocalDate date, int startHour,
                                       int endHour, BigDecimal price, User actor) {
        TimeSlot slot = getSlotEntity(slotId);
        venueService.assertCanManage(slot.getVenue(), actor);

        if (venueId != null && !slot.getVenue().getId().equals(venueId)) {
            throw new BusinessRuleException("A slot cannot be moved to a different venue.");
        }
        validateHours(startHour, endHour);

        LocalTime start = LocalTime.of(startHour, 0);
        if (timeSlotRepository.existsByVenueIdAndSlotDateAndStartTimeAndIdNot(
                slot.getVenue().getId(), date, start, slotId)) {
            throw new BusinessRuleException("Another slot already exists at " + start + " on " + date + ".");
        }

        slot.setSlotDate(date);
        slot.setStartTime(start);
        slot.setEndTime(endTimeFor(endHour));
        slot.setPrice(price);
        return TimeSlotResponse.from(timeSlotRepository.save(slot), true);
    }

    @Transactional
    public void deleteSlot(Long slotId, User actor) {
        TimeSlot slot = getSlotEntity(slotId);
        venueService.assertCanManage(slot.getVenue(), actor);
        if (bookingRepository.existsBySlotId(slotId)) {
            throw new BusinessRuleException(
                "This slot has booking history and cannot be deleted. Cancel the booking instead.");
        }
        timeSlotRepository.delete(slot);
    }

    private void validateHours(int startHour, int endHour) {
        if (startHour < 0 || startHour > 23) {
            throw new BusinessRuleException("Start hour must be between 0 and 23.");
        }
        if (endHour < 1 || endHour > 24) {
            throw new BusinessRuleException("End hour must be between 1 and 24.");
        }
        if (endHour <= startHour) {
            throw new BusinessRuleException("End hour must be greater than start hour.");
        }
    }

    private LocalTime endTimeFor(int endHour) {
        return (endHour == 24) ? LocalTime.of(23, 59) : LocalTime.of(endHour, 0);
    }
}