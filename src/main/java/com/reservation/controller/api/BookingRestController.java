package com.reservation.controller.api;

import com.reservation.dto.BookingResponse;
import com.reservation.dto.CreateBookingRequest;
import com.reservation.entity.User;
import com.reservation.service.BookingService;
import com.reservation.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/bookings")
public class BookingRestController {

    private final BookingService bookingService;
    private final UserService userService;

    public BookingRestController(BookingService bookingService, UserService userService) {
        this.bookingService = bookingService;
        this.userService = userService;
    }

    @PostMapping
    public ResponseEntity<BookingResponse> createBooking(
            @Valid @RequestBody CreateBookingRequest request,
            @AuthenticationPrincipal UserDetails principal) {
        User user = currentUser(principal);
        BookingResponse booking = bookingService.bookSlot(request.slotId(), user);
        return ResponseEntity.status(HttpStatus.CREATED).body(booking);
    }

    @GetMapping("/my")
    public List<BookingResponse> myBookings(@AuthenticationPrincipal UserDetails principal) {
        User user = currentUser(principal);
        return bookingService.getUserBookings(user.getId());
    }

    @GetMapping("/{id}")
    public BookingResponse getBooking(@PathVariable Long id,
                                      @AuthenticationPrincipal UserDetails principal) {
        return bookingService.getBooking(id, currentUser(principal));
    }

    @PatchMapping("/{id}/cancel")
    public BookingResponse cancelBooking(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails principal) {
        return bookingService.cancelBooking(id, currentUser(principal));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBooking(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails principal) {
        bookingService.deleteBooking(id, currentUser(principal));
        return ResponseEntity.noContent().build();
    }

    private User currentUser(UserDetails principal) {
        return userService.getByEmail(principal.getUsername());
    }
}
