package com.boursify.scholarship;

import com.boursify.country.Country;
import com.boursify.country.CountryRepository;
import jakarta.persistence.EntityNotFoundException;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ScholarshipCatalogService {

    private final ScholarshipRepository scholarshipRepository;
    private final CountryRepository countryRepository;

    public ScholarshipCatalogService(
            ScholarshipRepository scholarshipRepository,
            CountryRepository countryRepository) {
        this.scholarshipRepository = scholarshipRepository;
        this.countryRepository = countryRepository;
    }

    public Page<ScholarshipResponse> findOpenOffers(
            String countrySlug,
            String level,
            String field,
            String fundingType,
            String university,
            String language,
            String keyword,
            LocalDate deadlineBefore,
            String sort,
            int page,
            int size) {
        Country country = countryRepository.findBySlugAndEnabledTrue(countrySlug)
                .orElseThrow(() -> new EntityNotFoundException("Destination not found: " + countrySlug));

        Specification<Scholarship> specification = belongsToCountry(country.getId())
                .and(isOpenToday())
                .and(containsCollectionValue("levels", level))
                .and(containsCollectionValue("fields", field))
                .and(containsCollectionValue("fundingTypes", fundingType))
                .and(containsCollectionValue("languages", language))
                .and(containsIgnoreCase("university", university))
                .and(containsKeyword(keyword))
                .and(deadlineIsBefore(deadlineBefore))
                .and(relevanceOrder(sort, keyword));

        Pageable pageable = PageRequest.of(Math.max(0, page), Math.max(1, Math.min(size, 50)), sortFor(sort));
        return scholarshipRepository.findAll(specification, pageable).map(ScholarshipResponse::from);
    }

    public ScholarshipResponse findPublicDetails(Long id) {
        Scholarship scholarship = scholarshipRepository.findByIdAndStatusIn(
                        id, List.of(ScholarshipStatus.PUBLISHED, ScholarshipStatus.EXPIRED))
                .orElseThrow(() -> new EntityNotFoundException("Scholarship not found: " + id));
        return ScholarshipResponse.from(scholarship);
    }

    private static Specification<Scholarship> belongsToCountry(Long countryId) {
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(root.get("country").get("id"), countryId);
    }

    private static Specification<Scholarship> isOpenToday() {
        LocalDate today = LocalDate.now();
        return (root, query, criteriaBuilder) -> criteriaBuilder.and(
                criteriaBuilder.equal(root.get("status"), ScholarshipStatus.PUBLISHED),
                criteriaBuilder.greaterThanOrEqualTo(root.get("deadline"), today),
                criteriaBuilder.or(
                        criteriaBuilder.isNull(root.get("opensAt")),
                        criteriaBuilder.lessThanOrEqualTo(root.get("opensAt"), today)));
    }

    private static Specification<Scholarship> containsCollectionValue(String collectionName, String value) {
        if (value == null || value.isBlank()) {
            return Specification.where(null);
        }
        return (root, query, criteriaBuilder) -> {
            query.distinct(true);
            return criteriaBuilder.like(
                    criteriaBuilder.lower(root.join(collectionName)),
                    "%" + value.trim().toLowerCase(Locale.ROOT) + "%");
        };
    }

    private static Specification<Scholarship> containsIgnoreCase(String fieldName, String value) {
        if (value == null || value.isBlank()) {
            return Specification.where(null);
        }
        return (root, query, criteriaBuilder) -> criteriaBuilder.like(
                criteriaBuilder.lower(root.get(fieldName)),
                "%" + value.trim().toLowerCase(Locale.ROOT) + "%");
    }

    private static Specification<Scholarship> containsKeyword(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return Specification.where(null);
        }
        String pattern = "%" + keyword.trim().toLowerCase(Locale.ROOT) + "%";
        return (root, query, criteriaBuilder) -> criteriaBuilder.or(
                criteriaBuilder.like(criteriaBuilder.lower(root.get("title")), pattern),
                criteriaBuilder.like(criteriaBuilder.lower(root.get("summary")), pattern),
                criteriaBuilder.like(criteriaBuilder.lower(root.get("university")), pattern),
                criteriaBuilder.like(criteriaBuilder.lower(root.get("organizer")), pattern));
    }

    private static Specification<Scholarship> deadlineIsBefore(LocalDate deadlineBefore) {
        if (deadlineBefore == null) {
            return Specification.where(null);
        }
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.lessThanOrEqualTo(root.get("deadline"), deadlineBefore);
    }

    private static Specification<Scholarship> relevanceOrder(String sort, String keyword) {
        if (sort == null || !sort.equalsIgnoreCase("relevance")) {
            return Specification.where(null);
        }
        return (root, query, criteriaBuilder) -> {
            if (query.getResultType() != Long.class) {
                if (keyword == null || keyword.isBlank()) {
                    query.orderBy(criteriaBuilder.desc(root.get("publishedAt")));
                } else {
                    String pattern = "%" + keyword.trim().toLowerCase(Locale.ROOT) + "%";
                    query.orderBy(
                            criteriaBuilder.asc(criteriaBuilder.selectCase()
                                    .when(criteriaBuilder.like(criteriaBuilder.lower(root.get("title")), pattern), 0)
                                    .when(criteriaBuilder.like(criteriaBuilder.lower(root.get("university")), pattern), 1)
                                    .when(criteriaBuilder.like(criteriaBuilder.lower(root.get("summary")), pattern), 2)
                                    .otherwise(3)),
                            criteriaBuilder.asc(root.get("deadline")));
                }
            }
            return criteriaBuilder.conjunction();
        };
    }

    private static Sort sortFor(String sort) {
        if (sort == null) {
            return Sort.by(Sort.Direction.ASC, "deadline");
        }
        return switch (sort.toLowerCase(Locale.ROOT)) {
            case "published", "publication" -> Sort.by(Sort.Direction.DESC, "publishedAt");
            case "relevance" -> Sort.unsorted();
            case "deadline" -> Sort.by(Sort.Direction.ASC, "deadline");
            default -> throw new IllegalArgumentException("Unsupported sort: " + sort);
        };
    }
}
