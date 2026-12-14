package com.reservation.dto;

import com.reservation.entity.Role;
import com.reservation.entity.User;

public record UserProfileResponse(
    Long id,
    String name,
    String email,
    Role role
) {
    public static UserProfileResponse from(User user) {
        return new UserProfileResponse(
            user.getId(),
            user.getName(),
            user.getEmail(),
            user.getRole()
        );
    }
}
