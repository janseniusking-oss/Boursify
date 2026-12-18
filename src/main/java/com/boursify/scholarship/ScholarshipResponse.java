package com.boursify.scholarship;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.Set;

public record ScholarshipResponse(
        Long id,
        String title,
        String summary,
        String eligibilityCriteria,
        String fundingSummary,
        Integer durationMonths,
        String countrySlug,
        String countryName,
        String university,
        String organizer,
        String sourceName,
        String sourceUrl,
        OffsetDateTime sourceVerifiedAt,
        String officialApplicationUrl,
        OffsetDateTime officialLinkVerifiedAt,
        LocalDate opensAt,
        LocalDate deadline,
        OffsetDateTime publishedAt,
        ScholarshipStatus status,
        Set<String> levels,
        Set<String> fields,
        Set<String> fundingTypes,
        Set<String> languages,
        Set<String> acceptedNationalities,
        Set<String> requirements,
        Integer remainingPlaces,
        String remainingPlacesSource,
        OffsetDateTime remainingPlacesUpdatedAt) {

    public static ScholarshipResponse from(Scholarship scholarship) {
        boolean hasVerifiedPlaces = scholarship.getRemainingPlaces() != null
                && scholarship.isRemainingPlacesSourceAuthorized()
                && scholarship.getRemainingPlacesSource() != null
                && !scholarship.getRemainingPlacesSource().isBlank()
                && scholarship.getRemainingPlacesUpdatedAt() != null;

        return new ScholarshipResponse(
                scholarship.getId(),
                scholarship.getTitle(),
                scholarship.getSummary(),
                scholarship.getEligibilityCriteria(),
                scholarship.getFundingSummary(),
                scholarship.getDurationMonths(),
                scholarship.getCountry().getSlug(),
                scholarship.getCountry().getName(),
                scholarship.getUniversity(),
                scholarship.getOrganizer(),
                scholarship.getSourceName(),
                scholarship.getSourceUrl(),
                scholarship.getSourceVerifiedAt(),
                scholarship.getOfficialApplicationUrl(),
                scholarship.getOfficialLinkVerifiedAt(),
                scholarship.getOpensAt(),
                scholarship.getDeadline(),
                scholarship.getPublishedAt(),
                scholarship.getStatus(),
                scholarship.getLevels(),
                scholarship.getFields(),
                scholarship.getFundingTypes(),
                scholarship.getLanguages(),
                scholarship.getAcceptedNationalities(),
                scholarship.getRequirements(),
                hasVerifiedPlaces ? scholarship.getRemainingPlaces() : null,
                hasVerifiedPlaces ? scholarship.getRemainingPlacesSource() : null,
                hasVerifiedPlaces ? scholarship.getRemainingPlacesUpdatedAt() : null);
    }
}
