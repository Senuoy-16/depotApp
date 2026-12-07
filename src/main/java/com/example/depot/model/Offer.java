package com.example.depot.model;

import com.example.depot.enums.SpaceType;
import jakarta.persistence.*;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "offers",
        check = {
                @CheckConstraint(name = "ck_offer_area_positive",
                        constraint = "available_area_sqm > 0"),
                @CheckConstraint(name = "ck_offer_price_positive",
                        constraint = "offer_daily_price > 0"),
                @CheckConstraint(name = "ck_offer_dates_order",
                        constraint = "offer_end_date >= offer_start_date")
        },
        indexes = {
                @Index(
                        name = "idx_offer_user",
                        columnList = "user_id"
                ),
                @Index(
                        name = "idx_offer_type_price",
                        columnList = "offer_space_type, offer_daily_price"
                ),
                @Index(
                        name = "idx_offer_type_area",
                        columnList = "offer_space_type, available_area_sqm"
                ),
                @Index(
                        name = "idx_offer_start_date",
                        columnList = "offer_start_date"
                )
        }
)
public class Offer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "An owner account is required.")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @NotBlank(message = "Title is required.")
    @Size(max = 150, message = "Title must be at most {max} characters.")
    @Column(name = "offer_title", nullable = false, length = 150)
    private String offerTitle;

    @Size(max = 2000, message = "Description must be at most {max} characters.")
    @Column(name = "offer_description", columnDefinition = "TEXT")
    private String offerDescription;

    @NotNull(message = "Available area is required.")
    @Positive(message = "Available area must be greater than 0.")
    @Column(name = "available_area_sqm", nullable = false)
    private Double availableAreaSqm;

    @NotNull(message = "Please select a location on the map.")
    @Column(name = "offer_latitude", nullable = false)
    private Double offerLatitude;

    @NotNull(message = "Please select a location on the map.")
    @Column(name = "offer_longitude", nullable = false)
    private Double offerLongitude;

    @NotNull(message = "Space type is required.")
    @Enumerated(EnumType.STRING)
    @Column(name = "offer_space_type", nullable = false)
    private SpaceType offerSpaceType;

    @NotNull(message = "Daily price is required.")
    @Positive(message = "Daily price must be greater than 0.")
    @Column(name = "offer_daily_price", nullable = false)
    private Double offerDailyPrice;

    @NotNull(message = "Start date is required.")
    @Column(name = "offer_start_date", nullable = false)
    private LocalDate offerStartDate;

    @NotNull(message = "End date is required.")
    @Column(name = "offer_end_date", nullable = false)
    private LocalDate offerEndDate;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime CreatedAt;

    @PrePersist
    void onCreate() {
        CreatedAt = LocalDateTime.now();
    }

    /**
     * Cross-field rule that standard annotations cannot express.
     * Null dates are reported by @NotNull, so they are considered valid here.
     * (Entities use field access, so JPA ignores this method.)
     */
    @AssertTrue(message = "End date cannot be before the start date.")
    private boolean isDateRangeValid() {
        return offerStartDate == null || offerEndDate == null
                || !offerEndDate.isBefore(offerStartDate);
    }

    // Getters and Setters
    public Long getId() { return id; }

    public User getOwner() { return user; }
    public void setOwner(User owner) { this.user = owner; }

    public String getOfferTitle() { return offerTitle; }
    public void setOfferTitle(String offerTitle) { this.offerTitle = offerTitle; }

    public String getOfferDescription() { return offerDescription; }
    public void setOfferDescription(String offerDescription) {
        this.offerDescription = offerDescription;
    }

    public Double getAvailableAreaSqm() { return availableAreaSqm; }
    public void setAvailableAreaSqm(Double availableAreaSqm) {
        this.availableAreaSqm = availableAreaSqm;
    }

    public Double getOfferLatitude() { return offerLatitude; }
    public void setOfferLatitude(Double offerLatitude) {
        this.offerLatitude = offerLatitude;
    }

    public Double getOfferLongitude() { return offerLongitude; }
    public void setOfferLongitude(Double offerLongitude) {
        this.offerLongitude = offerLongitude;
    }

    public SpaceType getOfferSpaceType() { return offerSpaceType; }
    public void setOfferSpaceType(SpaceType offerSpaceType) {
        this.offerSpaceType = offerSpaceType;
    }

    public Double getOfferDailyPrice() { return offerDailyPrice; }
    public void setOfferDailyPrice(Double offerDailyPrice) {
        this.offerDailyPrice = offerDailyPrice;
    }

    public LocalDate getOfferStartDate() { return offerStartDate; }
    public void setOfferStartDate(LocalDate offerStartDate) {
        this.offerStartDate = offerStartDate;
    }

    public LocalDate getOfferEndDate() { return offerEndDate; }
    public void setOfferEndDate(LocalDate offerEndDate) {
        this.offerEndDate = offerEndDate;
    }

    public LocalDateTime getCreatedAt() { return CreatedAt; }
}