package com.boursify.country;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CountryRepository extends JpaRepository<Country, Long> {

    List<Country> findAllByEnabledTrueOrderByNameAsc();

    Optional<Country> findBySlugAndEnabledTrue(String slug);

    boolean existsByIsoCode(String isoCode);
}
