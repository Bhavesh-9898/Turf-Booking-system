package com.reservation.controller.web;

import com.reservation.entity.User;
import com.reservation.service.NotificationService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class NotificationWebController {

    private final NotificationService notificationService;
    private final com.reservation.service.UserService userService;

    public NotificationWebController(NotificationService notificationService,
                                     com.reservation.service.UserService userService) {
        this.notificationService = notificationService;
        this.userService = userService;
    }

    private User currentUser(org.springframework.security.core.userdetails.UserDetails principal) {
        return userService.getByEmail(principal.getUsername());
    }

    @GetMapping("/notifications")
    public String listNotifications(@AuthenticationPrincipal UserDetails principal, Model model) {
        User user = currentUser(principal);
        model.addAttribute("notifications", notificationService.getUserNotifications(user));
        model.addAttribute("unreadCount", notificationService.getUnreadCount(user));
        return "notifications";
    }

    @PostMapping("/notifications/{id}/read")
    public String markAsRead(@PathVariable Long id,
                             @AuthenticationPrincipal UserDetails principal,
                             RedirectAttributes redirectAttributes) {
        try {
            notificationService.markAsRead(id, currentUser(principal));
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/notifications";
    }

    @PostMapping("/notifications/read-all")
    public String markAllAsRead(@AuthenticationPrincipal UserDetails principal) {
        notificationService.markAllAsRead(currentUser(principal));
        return "redirect:/notifications";
    }
}