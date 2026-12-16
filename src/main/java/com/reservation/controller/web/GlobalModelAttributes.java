package com.reservation.controller.web;

import com.reservation.service.NotificationService;
import com.reservation.service.UserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class GlobalModelAttributes {

    private final NotificationService notificationService;
    private final UserService userService;

    public GlobalModelAttributes(NotificationService notificationService, UserService userService) {
        this.notificationService = notificationService;
        this.userService = userService;
    }

    @ModelAttribute("unreadNotificationCount")
    public Long addUnreadNotificationCount(@AuthenticationPrincipal UserDetails principal) {
        if (principal == null) {
            return 0L;
        }
        try {
            var user = userService.getByEmail(principal.getUsername());
            return notificationService.getUnreadCount(user);
        } catch (Exception e) {
            return 0L;
        }
    }
}