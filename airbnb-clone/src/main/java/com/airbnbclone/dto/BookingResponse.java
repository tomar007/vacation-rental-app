package com.airbnbclone.dto;

import com.airbnbclone.model.Booking;
import com.airbnbclone.model.BookingStatus;

import java.math.BigDecimal;
import java.time.LocalDate;

public record BookingResponse(
        Long id,
        Long propertyId,
        String propertyTitle,
        Long guestId,
        String guestName,
        LocalDate checkIn,
        LocalDate checkOut,
        BigDecimal totalPrice,
        BookingStatus status
) {
    public static BookingResponse from(Booking b) {
        return new BookingResponse(
                b.getId(),
                b.getProperty().getId(),
                b.getProperty().getTitle(),
                b.getGuest().getId(),
                b.getGuest().getFullName(),
                b.getCheckIn(),
                b.getCheckOut(),
                b.getTotalPrice(),
                b.getStatus()
        );
    }
}
