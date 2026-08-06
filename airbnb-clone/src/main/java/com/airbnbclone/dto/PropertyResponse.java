package com.airbnbclone.dto;

import com.airbnbclone.model.Property;

import java.io.Serializable;
import java.math.BigDecimal;

public record PropertyResponse(
        Long id,
        String title,
        String description,
        String city,
        String country,
        BigDecimal pricePerNight,
        Integer maxGuests,
        Long hostId,
        String hostName
) {
    public static PropertyResponse from(Property p) {
        return new PropertyResponse(
                p.getId(),
                p.getTitle(),
                p.getDescription(),
                p.getCity(),
                p.getCountry(),
                p.getPricePerNight(),
                p.getMaxGuests(),
                p.getHost().getId(),
                p.getHost().getFullName()
        );
    }
}
