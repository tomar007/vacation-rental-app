package com.airbnbclone.service;

import com.airbnbclone.dto.BookingRequest;
import com.airbnbclone.dto.BookingResponse;
import com.airbnbclone.exception.*;
import com.airbnbclone.model.*;
import com.airbnbclone.repository.BookingRepository;
import com.airbnbclone.repository.PropertyRepository;
import com.airbnbclone.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BookingService {

  private final BookingRepository bookingRepository;
  private final PropertyRepository propertyRepository;
  private final UserRepository userRepository;

  /**
   * @Transactional means everything in this method either all succeeds or all rolls back together.
   * If the overlap check passes but the save() a few lines later somehow fails, you don't end up
   * with a half-created booking sitting in the database.
   *
   * <p>The overlap check + booking save happening inside ONE transaction is necessary but NOT
   * sufficient to fully prevent double bookings under concurrency - two transactions can both pass
   * the overlap check before either commits (see the class-level notes in
   * BookingRepository.findOverlapping). That's what the optimistic lock at the bottom of this
   * method is for: it's the actual concurrency safety net, not the overlap check.
   */
  @Transactional
  public BookingResponse createBooking(BookingRequest request) {
    if (!request.checkIn().isBefore(request.checkOut())) {
      throw new IllegalArgumentException("checkIn must be before checkOut");
    }

    Property property =
        propertyRepository
            .findById(request.propertyId())
            .orElseThrow(
                () -> new ResourceNotFoundException("Property not found: " + request.propertyId()));

    if (request.totalGuests() > property.getMaxGuests()) {
      throw new GuestCapacityExceededException(
          "Requested "
              + request.totalGuests()
              + " guests exceeds max capacity of "
              + property.getMaxGuests());
    }

    User guest =
        userRepository
            .findById(request.guestId())
            .orElseThrow(
                () -> new ResourceNotFoundException("Guest not found: " + request.guestId()));

    if(!guest.getRoles().contains(Role.GUEST)){
        throw new UnauthenticatedException(
                "Missing role : " + Role.GUEST + " from user id : " + guest.getId() + " to create a booking");
    }

    List<Booking> overlaps =
        bookingRepository.findOverlapping(property.getId(), request.checkIn(), request.checkOut());

    if (!overlaps.isEmpty()) {
      throw new BookingConflictException(
          "Property is already booked for some or all of the requested dates");
    }

    long nights = ChronoUnit.DAYS.between(request.checkIn(), request.checkOut());
    BigDecimal totalPrice = property.getPricePerNight().multiply(BigDecimal.valueOf(nights));

    Booking booking = new Booking();
    booking.setProperty(property);
    booking.setGuest(guest);
    booking.setCheckIn(request.checkIn());
    booking.setCheckOut(request.checkOut());
    booking.setTotalPrice(totalPrice);
    booking.setTotalGuests(request.totalGuests());
    booking.setStatus(BookingStatus.CONFIRMED);

    Booking saved = bookingRepository.save(booking);

    /**
     * The actual concurrency safety net --- Touching and saving the Property forces Hibernate to
     * check its @Version column. If another transaction already booked this property (and thus
     * already bumped the version) between our overlap check above and this line, this save throws
     * ObjectOptimisticLockingFailureException, our whole transaction rolls back (including the
     * Booking we just created), and the caller gets a 409 telling them to retry. See
     * GlobalExceptionHandler for how that gets turned into an HTTP response.
     */
    property.setUpdatedAt(LocalDateTime.now());
    propertyRepository.save(property);

    return BookingResponse.from(saved);
  }

  public BookingResponse getBooking(Long id) {
    Booking booking =
        bookingRepository
            .findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Booking not found: " + id));
    return BookingResponse.from(booking);
  }

  public List<BookingResponse> getBookingsForProperty(Long propertyId) {
    return bookingRepository.findByPropertyId(propertyId).stream()
        .map(BookingResponse::from)
        .toList();
  }

  public List<BookingResponse> getBookingsForGuest(Long guestId) {
    return bookingRepository.findByGuestId(guestId).stream().map(BookingResponse::from).toList();
  }

  @Transactional
  public BookingResponse cancelBooking(Long id) {
    Booking booking =
        bookingRepository
            .findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Booking not found: " + id));

    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

    if (!(authentication != null && authentication.getPrincipal() instanceof User user)) {
      throw new UnauthenticatedException("You must be logged in to cancel a booking");
    }

    if (!booking.getGuest().getId().equals(user.getId())) {
      throw new UnauthorizedActionException("Only the owner is allowed to cancel this booking");
    }

    booking.setStatus(BookingStatus.CANCELLED);
    return BookingResponse.from(bookingRepository.save(booking));
  }
}
