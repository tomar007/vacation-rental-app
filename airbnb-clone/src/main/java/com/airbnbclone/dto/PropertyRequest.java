package com.airbnbclone.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record PropertyRequest(
        @NotBlank String title,
        String description,
        @NotBlank String city,
        @NotBlank String country,
        @NotNull @Positive BigDecimal pricePerNight,
        Integer maxGuests,
        @NotNull Long hostId
) {
}
