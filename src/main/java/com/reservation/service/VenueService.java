package com.reservation.service;

import com.reservation.dto.CreateVenueRequest;
import com.reservation.dto.VenueResponse;
import com.reservation.entity.Role;
import com.reservation.entity.User;
import com.reservation.entity.Venue;
import com.reservation.entity.VenueType;
import com.reservation.exception.BusinessRuleException;
import com.reservation.exception.ResourceNotFoundException;
import com.reservation.exception.UnauthorizedActionException;
import com.reservation.repository.BookingRepository;
import com.reservation.repository.VenueRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
public class VenueService {

    private final VenueRepository venueRepository;
    private final BookingRepository bookingRepository;

    public VenueService(VenueRepository venueRepository, BookingRepository bookingRepository) {
        this.venueRepository = venueRepository;
        this.bookingRepository = bookingRepository;
    }

    @Transactional(readOnly = true)
    public List<VenueResponse> searchVenues(VenueType type, String city) {
        String normalizedCity = (city != null && !city.isBlank()) ? city.trim() : null;
        return venueRepository.searchActiveVenues(type, normalizedCity)
            .stream()
            .map(VenueResponse::from)
            .toList();
    }

    /**
     * Admin listing: includes inactive venues and filters in memory (small data set).
     */
    @Transactional(readOnly = true)
    public List<VenueResponse> getAllVenues(VenueType type, String city) {
        String cityTerm = (city == null) ? null : city.trim().toLowerCase(Locale.ROOT);
        return venueRepository.findAllByOrderByCreatedAtDesc()
            .stream()
            .filter(v -> type == null || v.getType() == type)
            .filter(v -> cityTerm == null || cityTerm.isEmpty()
                || v.getCity().toLowerCase(Locale.ROOT).contains(cityTerm))
            .map(VenueResponse::from)
            .toList();
    }

    @Transactional(readOnly = true)
    public Venue getVenueEntity(Long id) {
        return venueRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Venue not found with id: " + id));
    }

    @Transactional(readOnly = true)
    public VenueResponse getVenue(Long id) {
        return VenueResponse.from(getVenueEntity(id));
    }

    @Transactional(readOnly = true)
    public List<VenueResponse> getOwnerVenues(Long ownerId) {
        return venueRepository.findByOwnerIdOrderByCreatedAtDesc(ownerId)
            .stream()
            .map(VenueResponse::from)
            .toList();
    }

    @Transactional
    public VenueResponse createVenue(CreateVenueRequest request, User owner) {
        assertOwnerOrAdmin(owner);
        Venue venue = new Venue();
        venue.setOwner(owner);
        applyRequest(venue, request);
        venue.setActive(true);
        return VenueResponse.from(venueRepository.save(venue));
    }

    @Transactional
    public VenueResponse updateVenue(Long id, CreateVenueRequest request, User actor) {
        Venue venue = getVenueEntity(id);
        assertCanManage(venue, actor);
        applyRequest(venue, request);
        return VenueResponse.from(venueRepository.save(venue));
    }

    @Transactional
    public VenueResponse setActive(Long id, boolean active, User actor) {
        Venue venue = getVenueEntity(id);
        assertCanManage(venue, actor);
        venue.setActive(active);
        return VenueResponse.from(venueRepository.save(venue));
    }

    @Transactional
    public void deleteVenue(Long id, User actor) {
        Venue venue = getVenueEntity(id);
        assertCanManage(venue, actor);
        if (bookingRepository.countBookingsForVenue(id) > 0) {
            throw new BusinessRuleException(
                "This venue has existing bookings and cannot be deleted. Deactivate it instead.");
        }
        venueRepository.delete(venue);
    }

    /**
     * Throws unless the actor is an admin or the owner of the venue.
     */
    public void assertCanManage(Venue venue, User actor) {
        if (actor.getRole() == Role.ADMIN) {
            return;
        }
        if (venue.getOwner().getId().equals(actor.getId())) {
            return;
        }
        throw new UnauthorizedActionException("You do not own this venue.");
    }

    private void assertOwnerOrAdmin(User actor) {
        if (actor.getRole() != Role.OWNER && actor.getRole() != Role.ADMIN) {
            throw new UnauthorizedActionException("Only venue owners or admins can create venues.");
        }
    }

    private void applyRequest(Venue venue, CreateVenueRequest request) {
        venue.setName(request.name().trim());
        venue.setType(request.type());
        venue.setAddress(request.address().trim());
        venue.setCity(request.city().trim());
        venue.setHourlyRate(request.hourlyRate());
        venue.setDescription(request.description());
    }
}
