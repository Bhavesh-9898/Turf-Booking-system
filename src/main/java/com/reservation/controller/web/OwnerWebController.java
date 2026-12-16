package com.reservation.controller.web;

import com.reservation.dto.GenerateSlotsRequest;
import com.reservation.dto.VenueForm;
import com.reservation.entity.User;
import com.reservation.entity.Venue;
import com.reservation.entity.VenueType;
import com.reservation.service.BookingService;
import com.reservation.service.TimeSlotService;
import com.reservation.service.UserService;
import com.reservation.service.VenueService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

@Controller
@RequestMapping("/owner")
public class OwnerWebController {

    private final VenueService venueService;
    private final TimeSlotService timeSlotService;
    private final BookingService bookingService;
    private final UserService userService;

    public OwnerWebController(VenueService venueService,
                              TimeSlotService timeSlotService,
                              BookingService bookingService,
                              UserService userService) {
        this.venueService = venueService;
        this.timeSlotService = timeSlotService;
        this.bookingService = bookingService;
        this.userService = userService;
    }

    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal UserDetails principal, Model model) {
        User owner = currentUser(principal);
        model.addAttribute("venues", venueService.getOwnerVenues(owner.getId()));
        model.addAttribute("ownerBookings", bookingService.getOwnerBookings(owner.getId()));
        model.addAttribute("venueTypes", VenueType.values());
        model.addAttribute("today", LocalDate.now());
        return "owner-dashboard";
    }

    /* ------------------------------------------------------------------ */
    /* Venue CRUD for the logged-in owner                                  */
    /* ------------------------------------------------------------------ */

    @GetMapping("/venues/new")
    public String newVenueForm(Model model) {
        model.addAttribute("venueForm", new VenueForm());
        prepareVenueForm(model, "Add Venue", "/owner/venues", "/owner/dashboard");
        return "venue-form";
    }

    @PostMapping("/venues")
    public String createVenue(@Valid @ModelAttribute("venueForm") VenueForm form,
                              BindingResult bindingResult,
                              @AuthenticationPrincipal UserDetails principal,
                              Model model,
                              RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            prepareVenueForm(model, "Add Venue", "/owner/venues", "/owner/dashboard");
            return "venue-form";
        }
        try {
            venueService.createVenue(form.toCreateRequest(), currentUser(principal));
            redirectAttributes.addFlashAttribute("successMessage", "Venue added successfully!");
            return "redirect:/owner/dashboard";
        } catch (RuntimeException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            prepareVenueForm(model, "Add Venue", "/owner/venues", "/owner/dashboard");
            return "venue-form";
        }
    }

    @GetMapping("/venues/{id}/edit")
    public String editVenueForm(@PathVariable Long id,
                                @AuthenticationPrincipal UserDetails principal,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        try {
            Venue venue = venueService.getVenueEntity(id);
            venueService.assertCanManage(venue, currentUser(principal));
            model.addAttribute("venueForm", VenueForm.from(venue));
            prepareVenueForm(model, "Edit Venue", "/owner/venues/" + id, "/owner/dashboard");
            return "venue-form";
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/owner/dashboard";
        }
    }

    @PostMapping("/venues/{id}")
    public String updateVenue(@PathVariable Long id,
                              @Valid @ModelAttribute("venueForm") VenueForm form,
                              BindingResult bindingResult,
                              @AuthenticationPrincipal UserDetails principal,
                              Model model,
                              RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            prepareVenueForm(model, "Edit Venue", "/owner/venues/" + id, "/owner/dashboard");
            return "venue-form";
        }
        try {
            venueService.updateVenue(id, form.toCreateRequest(), currentUser(principal));
            redirectAttributes.addFlashAttribute("successMessage", "Venue updated successfully!");
            return "redirect:/owner/dashboard";
        } catch (RuntimeException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            prepareVenueForm(model, "Edit Venue", "/owner/venues/" + id, "/owner/dashboard");
            return "venue-form";
        }
    }

    @PostMapping("/venues/{id}/delete")
    public String deleteVenue(@PathVariable Long id,
                              @AuthenticationPrincipal UserDetails principal,
                              RedirectAttributes redirectAttributes) {
        try {
            venueService.deleteVenue(id, currentUser(principal));
            redirectAttributes.addFlashAttribute("successMessage", "Venue deleted.");
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/owner/dashboard";
    }

    /* ------------------------------------------------------------------ */
    /* Slot generation                                                     */
    /* ------------------------------------------------------------------ */

    @PostMapping("/venues/{id}/slots")
    public String generateSlots(@PathVariable Long id,
                                @Valid @ModelAttribute("generateSlotsForm") GenerateSlotsRequest form,
                                BindingResult bindingResult,
                                @AuthenticationPrincipal UserDetails principal,
                                RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage", firstError(bindingResult));
            return "redirect:/owner/dashboard";
        }
        try {
            var created = timeSlotService.generateHourlySlots(id, form, currentUser(principal));
            redirectAttributes.addFlashAttribute("successMessage",
                "Generated " + created.size() + " hourly slots.");
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/owner/dashboard";
    }

    private User currentUser(UserDetails principal) {
        return userService.getByEmail(principal.getUsername());
    }

    private String firstError(BindingResult bindingResult) {
        return bindingResult.getFieldError() != null
            ? bindingResult.getFieldError().getDefaultMessage()
            : "Invalid slot generation request.";
    }

    private void prepareVenueForm(Model model, String title, String action, String cancelUrl) {
        model.addAttribute("formTitle", title);
        model.addAttribute("formAction", action);
        model.addAttribute("cancelUrl", cancelUrl);
        model.addAttribute("venueTypes", VenueType.values());
    }
}