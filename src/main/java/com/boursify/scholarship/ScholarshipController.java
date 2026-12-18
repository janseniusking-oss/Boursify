package com.boursify.scholarship;

import java.time.LocalDate;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class ScholarshipController {

    private final ScholarshipCatalogService catalogService;

    public ScholarshipController(ScholarshipCatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @GetMapping("/countries/{slug}/scholarships")
    public Page<ScholarshipResponse> listOpenOffers(
            @PathVariable String slug,
            @RequestParam(required = false) String level,
            @RequestParam(required = false) String field,
            @RequestParam(required = false) String fundingType,
            @RequestParam(required = false) String university,
            @RequestParam(required = false) String language,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate deadlineBefore,
            @RequestParam(defaultValue = "deadline") String sort,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size) {
        return catalogService.findOpenOffers(
                slug, level, field, fundingType, university, language, keyword, deadlineBefore, sort, page, size);
    }

    @GetMapping("/scholarships/{id}")
    public ScholarshipResponse getPublicDetails(@PathVariable Long id) {
        return catalogService.findPublicDetails(id);
    }
}
