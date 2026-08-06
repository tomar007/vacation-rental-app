package com.airbnbclone.dto;

import org.hibernate.envers.RevisionType;

import java.math.BigDecimal;

public record PropertyHistoryResponse(
        Integer revId,
        RevisionType revType,
        Long id,
        String title,
        String description,
        String city,
        String country,
        BigDecimal pricePerNight,
        Integer maxGuests,
        Long changedByUserId
) {
    public static PropertyHistoryResponse from(
            Integer revId,
            RevisionType revType,
            Long id,
            String title,
            String description,
            String city,
            String country,
            BigDecimal pricePerNight,
            Integer maxGuests,
            Long changedByUserId) {
        return new PropertyHistoryResponse(
                revId,
                revType,
                id,
                title,
                description,
                city,
                country,
                pricePerNight,
                maxGuests,
                changedByUserId);
    }
}
