package com.airbnbclone.controller;

import com.airbnbclone.dto.BookingRequest;
import com.airbnbclone.dto.BookingResponse;
import com.airbnbclone.service.BookingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class BookingController {

  private final BookingService bookingService;

  @PostMapping
  public ResponseEntity<BookingResponse> createBooking(@Valid @RequestBody BookingRequest request) {
    BookingResponse created = bookingService.createBooking(request);
    return ResponseEntity.status(HttpStatus.CREATED).body(created);
  }

  @GetMapping("/{id}")
  public BookingResponse getBooking(@PathVariable Long id) {
    return bookingService.getBooking(id);
  }

  @GetMapping
  public List<BookingResponse> getBookings(
      @RequestParam(required = false) Long propertyId,
      @RequestParam(required = false) Long guestId) {
    if (propertyId != null) {
      return bookingService.getBookingsForProperty(propertyId);
    }
    if (guestId != null) {
      return bookingService.getBookingsForGuest(guestId);
    }
    throw new IllegalArgumentException("Provide either propertyId or guestId as a query param");
  }

  @PostMapping("/{id}/cancel")
  public BookingResponse cancelBooking(@PathVariable Long id) {
    return bookingService.cancelBooking(id);
  }
}
