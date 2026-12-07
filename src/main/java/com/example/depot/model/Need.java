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
        name = "needs",
        check = {
                @CheckConstraint(name = "ck_need_area_positive",
                        constraint = "requiredAreaSqm > 0"),
                @CheckConstraint(name = "ck_need_distance_positive",
                        constraint = "maximumDistanceKm > 0"),
                @CheckConstraint(name = "ck_need_budget_positive",
                        constraint = "maximumDailyBudget > 0"),
                @CheckConstraint(name = "ck_need_dates_order",
                        constraint = "needEndDate >= needStartDate")
        }
)
public class Need {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "A seeker account is required.")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @NotBlank(message = "Title is required.")
    @Size(max = 150, message = "Title must be at most {max} characters.")
    @Column(nullable = false, length = 150)
    private String needTitle;

    @Size(max = 2000, message = "Description must be at most {max} characters.")
    @Column(columnDefinition = "TEXT")
    private String needDescription;

    @NotNull(message = "Required area is required.")
    @Positive(message = "Required area must be greater than 0.")
    @Column(nullable = false)
    private Double requiredAreaSqm;

    @NotNull(message = "Please select a location on the map.")
    @Column(name = "need_latitude", nullable = false)
    private Double needLatitude;

    @NotNull(message = "Please select a location on the map.")
    @Column(name = "need_longitude", nullable = false)
    private Double needLongitude;

    @NotNull(message = "Maximum distance is required.")
    @Positive(message = "Maximum distance must be greater than 0.")
    @Column(nullable = false)
    private Double maximumDistanceKm;

    @NotNull(message = "Space type is required.")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SpaceType needSpaceType;

    @NotNull(message = "Maximum daily budget is required.")
    @Positive(message = "Maximum daily budget must be greater than 0.")
    @Column(nullable = false)
    private Double maximumDailyBudget;

    @NotNull(message = "Start date is required.")
    @Column(nullable = false)
    private LocalDate needStartDate;

    @NotNull(message = "End date is required.")
    @Column(nullable = false)
    private LocalDate needEndDate;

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
        return needStartDate == null || needEndDate == null
                || !needEndDate.isBefore(needStartDate);
    }

    // Getters and Setters

    public Long getId() { return id; }

    public User getSeeker() { return user; }
    public void setSeeker(User seeker) { this.user = seeker; }

    public String getNeedTitle() { return needTitle; }
    public void setNeedTitle(String needTitle) { this.needTitle = needTitle; }

    public String getNeedDescription() { return needDescription; }
    public void setNeedDescription(String needDescription) {
        this.needDescription = needDescription;
    }

    public Double getRequiredAreaSqm() { return requiredAreaSqm; }
    public void setRequiredAreaSqm(Double requiredAreaSqm) {
        this.requiredAreaSqm = requiredAreaSqm;
    }

    public Double getNeedLatitude() { return needLatitude; }
    public void setNeedLatitude(Double needLatitude) {
        this.needLatitude = needLatitude;
    }

    public Double getNeedLongitude() { return needLongitude; }
    public void setNeedLongitude(Double needLongitude) {
        this.needLongitude = needLongitude;
    }

    public Double getMaximumDistanceKm() { return maximumDistanceKm; }
    public void setMaximumDistanceKm(Double maximumDistanceKm) {
        this.maximumDistanceKm = maximumDistanceKm;
    }

    public SpaceType getNeedSpaceType() { return needSpaceType; }
    public void setNeedSpaceType(SpaceType needSpaceType) {
        this.needSpaceType = needSpaceType;
    }

    public Double getMaximumDailyBudget() { return maximumDailyBudget; }
    public void setMaximumDailyBudget(Double maximumDailyBudget) {
        this.maximumDailyBudget = maximumDailyBudget;
    }

    public LocalDate getNeedStartDate() { return needStartDate; }
    public void setNeedStartDate(LocalDate needStartDate) {
        this.needStartDate = needStartDate;
    }

    public LocalDate getNeedEndDate() { return needEndDate; }
    public void setNeedEndDate(LocalDate needEndDate) {
        this.needEndDate = needEndDate;
    }

    public LocalDateTime getCreatedAt() { return CreatedAt; }
}
