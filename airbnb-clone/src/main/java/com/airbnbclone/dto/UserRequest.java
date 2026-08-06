package com.airbnbclone.dto;

import com.airbnbclone.model.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import java.util.List;

/**
 * DTOs (Data Transfer Objects) separate what the API accepts/returns
 * from your internal @Entity classes. This matters because:
 * - You don't want clients able to set fields like "id" or "createdAt".
 * - Entities can have lazy-loaded relationships that break JSON
 *   serialization if returned directly.
 * A Java "record" is a concise way to write an immutable DTO.
 */
public record UserRequest(
        @NotBlank String fullName,
        @NotBlank @Email String email,
        @NotBlank String password,
        List<Role> roles
) {
}
