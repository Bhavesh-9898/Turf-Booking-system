package com.reservation.controller.web;

import com.reservation.entity.User;
import com.reservation.exception.BusinessRuleException;
import com.reservation.exception.SlotAlreadyBookedException;
import com.reservation.service.BookingService;
import com.reservation.service.UserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/bookings")
public class BookingWebController {

    private final BookingService bookingService;
    private final UserService userService;

    public BookingWebController(BookingService bookingService, UserService userService) {
        this.bookingService = bookingService;
        this.userService = userService;
    }

    @GetMapping("/my")
    public String myBookings(@AuthenticationPrincipal UserDetails principal, Model model) {
        User user = userService.getByEmail(principal.getUsername());
        model.addAttribute("bookings", bookingService.getUserBookings(user.getId()));
        return "my-bookings";
    }

    @PostMapping("/book")
    public String bookSlot(
            @RequestParam Long slotId,
            @RequestParam Long venueId,
            @RequestParam String date,
            @AuthenticationPrincipal UserDetails principal,
            RedirectAttributes redirectAttributes) {
        User user = userService.getByEmail(principal.getUsername());
        try {
            bookingService.bookSlot(slotId, user);
            redirectAttributes.addFlashAttribute("successMessage", "Slot booked successfully!");
            return "redirect:/bookings/my";
        } catch (SlotAlreadyBookedException | BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/venues/" + venueId + "?date=" + date;
        }
    }

    @PostMapping("/{id}/cancel")
    public String cancelBooking(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails principal,
            RedirectAttributes redirectAttributes) {
        User user = userService.getByEmail(principal.getUsername());
        try {
            bookingService.cancelBooking(id, user);
            redirectAttributes.addFlashAttribute("successMessage", "Booking cancelled.");
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/bookings/my";
    }
}
