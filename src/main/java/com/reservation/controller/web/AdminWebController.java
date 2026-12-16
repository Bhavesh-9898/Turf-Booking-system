package com.reservation.controller.web;

import com.reservation.dto.GenerateSlotsRequest;
import com.reservation.dto.SlotForm;
import com.reservation.dto.VenueForm;
import com.reservation.dto.VenueResponse;
import com.reservation.entity.TimeSlot;
import com.reservation.entity.User;
import com.reservation.entity.VenueType;
import com.reservation.service.BookingService;
import com.reservation.service.TimeSlotService;
import com.reservation.service.UserService;
import com.reservation.service.VenueService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;

/**
 * Admin-only management pages (JSP) with full CRUD for Venues and TimeSlots.
 * URL access is restricted to ROLE_ADMIN in {@code SecurityConfig}.
 */
@Controller
@RequestMapping("/admin")
public class AdminWebController {

    private final VenueService venueService;
    private final TimeSlotService timeSlotService;
    private final BookingService bookingService;
    private final UserService userService;

    public AdminWebController(VenueService venueService,
                              TimeSlotService timeSlotService,
                              BookingService bookingService,
                              UserService userService) {
        this.venueService = venueService;
        this.timeSlotService = timeSlotService;
        this.bookingService = bookingService;
        this.userService = userService;
    }

    @GetMapping({"", "/"})
    public String index() {
        return "redirect:/admin/venues";
    }

    /* ------------------------------------------------------------------ */
    /* Venues: list / create / read / update / delete                      */
    /* ------------------------------------------------------------------ */

    @GetMapping("/venues")
    public String listVenues(@RequestParam(required = false) VenueType type,
                             @RequestParam(required = false) String city,
                             Model model) {
        model.addAttribute("venues", venueService.getAllVenues(type, city));
        model.addAttribute("venueTypes", VenueType.values());
        model.addAttribute("selectedType", type);
        model.addAttribute("selectedCity", city);
        return "admin/venues";
    }

    @GetMapping("/venues/new")
    public String newVenueForm(Model model) {
        model.addAttribute("venueForm", new VenueForm());
        prepareVenueForm(model, "Add Venue", "/admin/venues", "/admin/venues");
        return "venue-form";
    }

    @PostMapping("/venues")
    public String createVenue(@Valid @ModelAttribute("venueForm") VenueForm form,
                              BindingResult bindingResult,
                              @AuthenticationPrincipal UserDetails principal,
                              Model model,
                              RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            prepareVenueForm(model, "Add Venue", "/admin/venues", "/admin/venues");
            return "venue-form";
        }
        try {
            venueService.createVenue(form.toCreateRequest(), currentUser(principal));
            redirectAttributes.addFlashAttribute("successMessage", "Venue created successfully.");
            return "redirect:/admin/venues";
        } catch (RuntimeException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            prepareVenueForm(model, "Add Venue", "/admin/venues", "/admin/venues");
            return "venue-form";
        }
    }

    @GetMapping("/venues/{id}/edit")
    public String editVenueForm(@PathVariable Long id, Model model) {
        model.addAttribute("venueForm", VenueForm.from(venueService.getVenueEntity(id)));
        prepareVenueForm(model, "Edit Venue", "/admin/venues/" + id, "/admin/venues");
        return "venue-form";
    }

    @PostMapping("/venues/{id}")
    public String updateVenue(@PathVariable Long id,
                              @Valid @ModelAttribute("venueForm") VenueForm form,
                              BindingResult bindingResult,
                              @AuthenticationPrincipal UserDetails principal,
                              Model model,
                              RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            prepareVenueForm(model, "Edit Venue", "/admin/venues/" + id, "/admin/venues");
            return "venue-form";
        }
        try {
            venueService.updateVenue(id, form.toCreateRequest(), currentUser(principal));
            redirectAttributes.addFlashAttribute("successMessage", "Venue updated successfully.");
            return "redirect:/admin/venues";
        } catch (RuntimeException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            prepareVenueForm(model, "Edit Venue", "/admin/venues/" + id, "/admin/venues");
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
        return "redirect:/admin/venues";
    }

    @PostMapping("/venues/{id}/toggle")
    public String toggleVenue(@PathVariable Long id,
                              @AuthenticationPrincipal UserDetails principal,
                              RedirectAttributes redirectAttributes) {
        try {
            User admin = currentUser(principal);
            boolean active = venueService.getVenueEntity(id).isActive();
            venueService.setActive(id, !active, admin);
            redirectAttributes.addFlashAttribute("successMessage",
                active ? "Venue deactivated." : "Venue activated.");
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/venues";
    }

    /* ------------------------------------------------------------------ */
    /* Time slots: list / create / update / delete                         */
    /* ------------------------------------------------------------------ */

    @GetMapping("/slots")
    public String listSlots(@RequestParam(required = false) Long venueId,
                            @RequestParam(required = false)
                            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                            Model model) {
        populateSlotsPage(model, venueId, date, null);
        return "admin/slots";
    }

    @PostMapping("/slots")
    public String createSlot(@Valid @ModelAttribute("slotForm") SlotForm form,
                             BindingResult bindingResult,
                             @AuthenticationPrincipal UserDetails principal,
                             Model model,
                             RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            populateSlotsPage(model, form.getVenueId(), form.getSlotDate(), form);
            return "admin/slots";
        }
        try {
            timeSlotService.createSlot(form.getVenueId(), form.getSlotDate(),
                form.getStartHour(), form.getEndHour(), form.getPrice(), currentUser(principal));
            redirectAttributes.addFlashAttribute("successMessage", "Time slot created.");
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/slots?venueId=" + form.getVenueId() + "&date=" + form.getSlotDate();
    }

    @GetMapping("/slots/{id}/edit")
    public String editSlotForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            TimeSlot slot = timeSlotService.getSlotEntity(id);
            SlotForm form = SlotForm.from(slot);
            model.addAttribute("slotForm", form);
            model.addAttribute("formAction", "/admin/slots/" + id);
            model.addAttribute("cancelUrl", "/admin/slots?venueId=" + form.getVenueId()
                + "&date=" + form.getSlotDate());
            model.addAttribute("slotVenueName", slot.getVenue().getName());
            return "admin/slot-form";
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/admin/slots";
        }
    }

    @PostMapping("/slots/{id}")
    public String updateSlot(@PathVariable Long id,
                             @Valid @ModelAttribute("slotForm") SlotForm form,
                             BindingResult bindingResult,
                             @AuthenticationPrincipal UserDetails principal,
                             Model model,
                             RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            prepareSlotForm(model, id, form);
            return "admin/slot-form";
        }
        try {
            timeSlotService.updateSlot(id, form.getVenueId(), form.getSlotDate(),
                form.getStartHour(), form.getEndHour(), form.getPrice(), currentUser(principal));
            redirectAttributes.addFlashAttribute("successMessage", "Time slot updated.");
            return "redirect:/admin/slots?venueId=" + form.getVenueId() + "&date=" + form.getSlotDate();
        } catch (RuntimeException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            prepareSlotForm(model, id, form);
            return "admin/slot-form";
        }
    }

    @PostMapping("/slots/{id}/delete")
    public String deleteSlot(@PathVariable Long id,
                             @AuthenticationPrincipal UserDetails principal,
                             RedirectAttributes redirectAttributes) {
        String redirect = "redirect:/admin/slots";
        try {
            TimeSlot slot = timeSlotService.getSlotEntity(id);
            redirect = "redirect:/admin/slots?venueId=" + slot.getVenue().getId()
                + "&date=" + slot.getSlotDate();
            timeSlotService.deleteSlot(id, currentUser(principal));
            redirectAttributes.addFlashAttribute("successMessage", "Time slot deleted.");
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return redirect;
    }

    @PostMapping("/slots/generate")
    public String generateSlots(@RequestParam Long venueId,
                                @Valid @ModelAttribute("generateSlotsForm") GenerateSlotsRequest form,
                                BindingResult bindingResult,
                                @AuthenticationPrincipal UserDetails principal,
                                RedirectAttributes redirectAttributes) {
        LocalDate returnDate = form.slotDate() != null ? form.slotDate() : LocalDate.now();
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage", firstError(bindingResult));
            return "redirect:/admin/slots?venueId=" + venueId + "&date=" + returnDate;
        }
        try {
            var created = timeSlotService.generateHourlySlots(venueId, form, currentUser(principal));
            redirectAttributes.addFlashAttribute("successMessage",
                "Generated " + created.size() + " hourly slots.");
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/slots?venueId=" + venueId + "&date=" + returnDate;
    }

    /* ------------------------------------------------------------------ */
    /* Bookings: admin overview + cancel                                   */
    /* ------------------------------------------------------------------ */

    @GetMapping("/bookings")
    public String listBookings(Model model) {
        model.addAttribute("bookings", bookingService.getAllBookings());
        return "admin/bookings";
    }

    @PostMapping("/bookings/{id}/cancel")
    public String cancelBooking(@PathVariable Long id,
                                @AuthenticationPrincipal UserDetails principal,
                                RedirectAttributes redirectAttributes) {
        try {
            bookingService.cancelBooking(id, currentUser(principal));
            redirectAttributes.addFlashAttribute("successMessage", "Booking cancelled.");
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/bookings";
    }

    /* ------------------------------------------------------------------ */
    /* Helpers                                                             */
    /* ------------------------------------------------------------------ */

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

    private void populateSlotsPage(Model model, Long venueId, LocalDate date, SlotForm form) {
        List<VenueResponse> venues = venueService.getAllVenues(null, null);
        model.addAttribute("venues", venues);

        if (venues.isEmpty()) {
            model.addAttribute("slots", List.of());
            model.addAttribute("selectedDate", date != null ? date : LocalDate.now());
            model.addAttribute("slotForm", form != null ? form : new SlotForm());
            return;
        }

        VenueResponse selected = venues.stream()
            .filter(v -> v.id().equals(venueId))
            .findFirst()
            .orElse(venues.get(0));
        LocalDate selectedDate = (date != null) ? date : LocalDate.now();

        model.addAttribute("selectedVenueId", selected.id());
        model.addAttribute("selectedVenueName", selected.name());
        model.addAttribute("selectedDate", selectedDate);
        model.addAttribute("slots", timeSlotService.getSlotsForDate(selected.id(), selectedDate));

        SlotForm slotForm = form;
        if (slotForm == null) {
            slotForm = new SlotForm();
            slotForm.setVenueId(selected.id());
            slotForm.setSlotDate(selectedDate);
            slotForm.setStartHour(9);
            slotForm.setEndHour(10);
            slotForm.setPrice(selected.hourlyRate());
        }
        model.addAttribute("slotForm", slotForm);
    }

    private void prepareSlotForm(Model model, Long slotId, SlotForm form) {
        model.addAttribute("formAction", "/admin/slots/" + slotId);
        model.addAttribute("cancelUrl", "/admin/slots?venueId=" + form.getVenueId()
            + "&date=" + form.getSlotDate());
        model.addAttribute("slotVenueName", form.getVenueId() == null
            ? "" : venueService.getVenue(form.getVenueId()).name());
    }
}