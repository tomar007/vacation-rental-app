package com.airbnbclone.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.envers.Audited;
import org.hibernate.envers.NotAudited;

import java.math.BigDecimal;

/**
 * A listing a host puts up for rent.
 *
 * <p>NOTE ON @Version: this is Hibernate's built-in support for OPTIMISTIC LOCKING. Every time a
 * row is updated, Hibernate checks the version number hasn't changed since you read it - if two
 * requests try to update the same property at once, the second one gets an OptimisticLockException
 * instead of silently overwriting the first. You don't need to use it yet (Phase 1 is just plain
 * CRUD), but it's here ready for Phase 2 when you build booking-conflict prevention.
 */
@Entity
@Audited
@Table(name = "properties")
@Getter
@Setter
@NoArgsConstructor
public class Property {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @NotBlank private String title;

  @Column(length = 2000)
  private String description;

  @NotAudited // exclude from audit
  @NotBlank
  private String city;

  @NotAudited // exclude from audit
  @NotBlank
  private String country;

  // BigDecimal, never double/float, for anything money-related.
  @Positive private BigDecimal pricePerNight;

  private Integer maxGuests;

  @NotAudited // exclude from audit
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "host_id", nullable = false)
  private User host;

  @Version private Long version;

  // Touched whenever a booking is created for this property, purely
  // to force Hibernate to check/bump the @Version above. See
  // BookingService.createBooking() for why.
  private java.time.LocalDateTime updatedAt;
}
