package com.airbnbclone.dto;

import com.airbnbclone.model.Role;
import com.airbnbclone.model.User;

import java.util.List;
import java.util.Set;

public record UserResponse(
        Long id,
        String fullName,
        String email,
        Set<Role> role
) {
    public static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getFullName(), user.getEmail(), user.getRoles());
    }
}
