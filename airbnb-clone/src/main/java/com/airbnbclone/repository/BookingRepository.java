package com.airbnbclone.repository;

import com.airbnbclone.model.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;


public interface BookingRepository extends JpaRepository<Booking, Long> {

    List<Booking> findByPropertyId(Long propertyId);

    List<Booking> findByGuestId(Long guestId);

    /**
     * Two date ranges [checkIn, checkOut) overlap if and only if:
     *   existing.checkIn < requested.checkOut  AND  existing.checkOut > requested.checkIn
     *
     * Worked example: existing booking is Mar 10-15. Someone requests Mar 14-18.
     *   existing.checkIn (10) < requested.checkOut (18) -> true
     *   existing.checkOut (15) > requested.checkIn (14) -> true
     *   Both true -> overlap. Correctly rejected even though neither range
     *   is fully "inside" the other.
     *
     * We only check PENDING/CONFIRMED bookings - a CANCELLED booking
     * shouldn't block new bookings for those dates.
     */
    @Query("""
            SELECT b FROM Booking b
            WHERE b.property.id = :propertyId
              AND b.status IN ('PENDING', 'CONFIRMED')
              AND b.checkIn < :checkOut
              AND b.checkOut > :checkIn
            """)
    List<Booking> findOverlapping(
            @Param("propertyId") Long propertyId,
            @Param("checkIn") LocalDate checkIn,
            @Param("checkOut") LocalDate checkOut
    );
}
