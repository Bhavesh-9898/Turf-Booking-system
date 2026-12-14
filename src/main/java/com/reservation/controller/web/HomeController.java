package com.reservation.controller.web;

import com.reservation.entity.VenueType;
import com.reservation.service.TimeSlotService;
import com.reservation.service.VenueService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;

@Controller
public class HomeController {

    private final VenueService venueService;
    private final TimeSlotService timeSlotService;

    public HomeController(VenueService venueService, TimeSlotService timeSlotService) {
        this.venueService = venueService;
        this.timeSlotService = timeSlotService;
    }

    @GetMapping("/")
    public String home(
            @RequestParam(required = false) VenueType type,
            @RequestParam(required = false) String city,
            Model model) {
        model.addAttribute("venues", venueService.searchVenues(type, city));
        model.addAttribute("selectedType", type);
        model.addAttribute("selectedCity", city);
        model.addAttribute("venueTypes", VenueType.values());
        return "index";
    }

    @GetMapping("/venues/{id}")
    public String venueDetail(
            @PathVariable Long id,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            Model model) {
        LocalDate selectedDate = (date != null) ? date : LocalDate.now();
        model.addAttribute("venue", venueService.getVenue(id));
        model.addAttribute("slots", timeSlotService.getSlotsForDate(id, selectedDate));
        model.addAttribute("selectedDate", selectedDate);
        return "venue-detail";
    }
}
