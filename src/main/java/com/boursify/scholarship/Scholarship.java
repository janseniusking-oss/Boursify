package com.boursify.scholarship;

import com.boursify.country.Country;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.net.URI;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.LinkedHashSet;
import java.util.Set;

@Entity
@Table(name = "scholarships")
public class Scholarship {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "country_id", nullable = false)
    private Country country;

    @Column(nullable = false, length = 240)
    private String title;

    @Column(nullable = false, length = 3000)
    private String summary;

    @Column(length = 3000)
    private String eligibilityCriteria;

    @Column(length = 1500)
    private String fundingSummary;

    private Integer durationMonths;

    @Column(length = 240)
    private String university;

    @Column(nullable = false, length = 240)
    private String organizer;

    @Column(nullable = false, length = 240)
    private String sourceName;

    @Column(nullable = false, length = 1000)
    private String sourceUrl;

    private OffsetDateTime sourceVerifiedAt;

    @Column(length = 1000)
    private String officialApplicationUrl;

    private OffsetDateTime officialLinkVerifiedAt;

    private LocalDate opensAt;

    @Column(nullable = false)
    private LocalDate deadline;

    private OffsetDateTime publishedAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ScholarshipStatus status = ScholarshipStatus.DRAFT;

    @ElementCollection
    @CollectionTable(name = "scholarship_levels", joinColumns = @JoinColumn(name = "scholarship_id"))
    @Column(name = "study_level", nullable = false, length = 80)
    private Set<String> levels = new LinkedHashSet<>();

    @ElementCollection
    @CollectionTable(name = "scholarship_fields", joinColumns = @JoinColumn(name = "scholarship_id"))
    @Column(name = "study_field", nullable = false, length = 120)
    private Set<String> fields = new LinkedHashSet<>();

    @ElementCollection
    @CollectionTable(name = "scholarship_funding_types", joinColumns = @JoinColumn(name = "scholarship_id"))
    @Column(name = "funding_type", nullable = false, length = 80)
    private Set<String> fundingTypes = new LinkedHashSet<>();

    @ElementCollection
    @CollectionTable(name = "scholarship_languages", joinColumns = @JoinColumn(name = "scholarship_id"))
    @Column(name = "language", nullable = false, length = 80)
    private Set<String> languages = new LinkedHashSet<>();

    @ElementCollection
    @CollectionTable(name = "scholarship_nationalities", joinColumns = @JoinColumn(name = "scholarship_id"))
    @Column(name = "nationality", nullable = false, length = 100)
    private Set<String> acceptedNationalities = new LinkedHashSet<>();

    @ElementCollection
    @CollectionTable(name = "scholarship_requirements", joinColumns = @JoinColumn(name = "scholarship_id"))
    @Column(name = "requirement", nullable = false, length = 500)
    private Set<String> requirements = new LinkedHashSet<>();

    private Integer remainingPlaces;

    @Column(length = 1000)
    private String remainingPlacesSource;

    private OffsetDateTime remainingPlacesUpdatedAt;

    private boolean remainingPlacesSourceAuthorized;

    protected Scholarship() {
    }

    @PrePersist
    @PreUpdate
    private void validatePublishedOffer() {
        if (status != ScholarshipStatus.PUBLISHED) {
            return;
        }
        requireText(sourceName, "A published scholarship must identify its source.");
        requireVerifiedHttpsUrl(sourceUrl, "A published scholarship must have a verified source URL.");
        if (sourceVerifiedAt == null) {
            throw new IllegalStateException("A published scholarship must include its source verification date.");
        }
        requireVerifiedHttpsUrl(officialApplicationUrl, "A published scholarship must have a verified official application URL.");
        if (officialLinkVerifiedAt == null) {
            throw new IllegalStateException("A published scholarship must include its official link verification date.");
        }
        if (deadline == null) {
            throw new IllegalStateException("A published scholarship must include an application deadline.");
        }
        if (remainingPlaces != null
                && (remainingPlaces < 0 || !remainingPlacesSourceAuthorized
                || remainingPlacesSource == null || remainingPlacesSource.isBlank()
                || remainingPlacesUpdatedAt == null)) {
            throw new IllegalStateException("Remaining places require an authorized source and update date.");
        }
    }

    void markExpired() {
        if (status == ScholarshipStatus.PUBLISHED) {
            status = ScholarshipStatus.EXPIRED;
        }
    }

    private static void requireText(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new IllegalStateException(message);
        }
    }

    private static void requireVerifiedHttpsUrl(String value, String message) {
        requireText(value, message);
        try {
            URI uri = URI.create(value);
            if (!"https".equalsIgnoreCase(uri.getScheme()) || uri.getHost() == null) {
                throw new IllegalStateException(message);
            }
        } catch (IllegalArgumentException exception) {
            throw new IllegalStateException(message, exception);
        }
    }

    public Long getId() {
        return id;
    }

    public Country getCountry() {
        return country;
    }

    public String getTitle() {
        return title;
    }

    public String getSummary() {
        return summary;
    }

    public String getEligibilityCriteria() {
        return eligibilityCriteria;
    }

    public String getFundingSummary() {
        return fundingSummary;
    }

    public Integer getDurationMonths() {
        return durationMonths;
    }

    public String getUniversity() {
        return university;
    }

    public String getOrganizer() {
        return organizer;
    }

    public String getSourceName() {
        return sourceName;
    }

    public String getSourceUrl() {
        return sourceUrl;
    }

    public OffsetDateTime getSourceVerifiedAt() {
        return sourceVerifiedAt;
    }

    public String getOfficialApplicationUrl() {
        return officialApplicationUrl;
    }

    public OffsetDateTime getOfficialLinkVerifiedAt() {
        return officialLinkVerifiedAt;
    }

    public LocalDate getOpensAt() {
        return opensAt;
    }

    public LocalDate getDeadline() {
        return deadline;
    }

    public OffsetDateTime getPublishedAt() {
        return publishedAt;
    }

    public ScholarshipStatus getStatus() {
        return status;
    }

    public Set<String> getLevels() {
        return Set.copyOf(levels);
    }

    public Set<String> getFields() {
        return Set.copyOf(fields);
    }

    public Set<String> getFundingTypes() {
        return Set.copyOf(fundingTypes);
    }

    public Set<String> getLanguages() {
        return Set.copyOf(languages);
    }

    public Set<String> getAcceptedNationalities() {
        return Set.copyOf(acceptedNationalities);
    }

    public Set<String> getRequirements() {
        return Set.copyOf(requirements);
    }

    public Integer getRemainingPlaces() {
        return remainingPlaces;
    }

    public String getRemainingPlacesSource() {
        return remainingPlacesSource;
    }

    public OffsetDateTime getRemainingPlacesUpdatedAt() {
        return remainingPlacesUpdatedAt;
    }

    public boolean isRemainingPlacesSourceAuthorized() {
        return remainingPlacesSourceAuthorized;
    }
}
