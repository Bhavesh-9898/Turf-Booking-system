package com.reservation.controller.api;

import com.reservation.dto.CreateVenueRequest;
import com.reservation.dto.GenerateSlotsRequest;
import com.reservation.dto.TimeSlotResponse;
import com.reservation.dto.VenueResponse;
import com.reservation.entity.User;
import com.reservation.entity.VenueType;
import com.reservation.service.TimeSlotService;
import com.reservation.service.UserService;
import com.reservation.service.VenueService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/venues")
public class VenueRestController {

    private final VenueService venueService;
    private final TimeSlotService timeSlotService;
    private final UserService userService;

    public VenueRestController(VenueService venueService,
                               TimeSlotService timeSlotService,
                               UserService userService) {
        this.venueService = venueService;
        this.timeSlotService = timeSlotService;
        this.userService = userService;
    }

    @GetMapping
    public List<VenueResponse> listVenues(
            @RequestParam(required = false) VenueType type,
            @RequestParam(required = false) String city) {
        return venueService.searchVenues(type, city);
    }

    @GetMapping("/{id}")
    public VenueResponse getVenue(@PathVariable Long id) {
        return venueService.getVenue(id);
    }

    @PostMapping
    public ResponseEntity<VenueResponse> createVenue(
            @Valid @RequestBody CreateVenueRequest request,
            @AuthenticationPrincipal UserDetails principal) {
        User owner = currentUser(principal);
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(venueService.createVenue(request, owner));
    }

    @PutMapping("/{id}")
    public VenueResponse updateVenue(
            @PathVariable Long id,
            @Valid @RequestBody CreateVenueRequest request,
            @AuthenticationPrincipal UserDetails principal) {
        return venueService.updateVenue(id, request, currentUser(principal));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteVenue(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails principal) {
        venueService.deleteVenue(id, currentUser(principal));
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/slots")
    public List<TimeSlotResponse> getSlots(
            @PathVariable Long id,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        LocalDate targetDate = (date != null) ? date : LocalDate.now();
        return timeSlotService.getSlotsForDate(id, targetDate);
    }

    @PostMapping("/{id}/slots/generate")
    public ResponseEntity<List<TimeSlotResponse>> generateSlots(
            @PathVariable Long id,
            @Valid @RequestBody GenerateSlotsRequest request,
            @AuthenticationPrincipal UserDetails principal) {
        User owner = currentUser(principal);
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(timeSlotService.generateHourlySlots(id, request, owner));
    }

    private User currentUser(UserDetails principal) {
        return userService.getByEmail(principal.getUsername());
    }
}
