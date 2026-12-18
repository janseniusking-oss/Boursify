package com.boursify.common;

import com.boursify.country.Country;
import com.boursify.country.CountryRepository;
import java.util.List;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class CountryDataInitializer implements ApplicationRunner {

    private final CountryRepository countryRepository;

    public CountryDataInitializer(CountryRepository countryRepository) {
        this.countryRepository = countryRepository;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        List<Country> destinations = List.of(
                new Country("china", "Chine", "CN"),
                new Country("south-korea", "Coree du Sud", "KR"),
                new Country("japan", "Japon", "JP"),
                new Country("france", "France", "FR"),
                new Country("germany", "Allemagne", "DE"),
                new Country("united-kingdom", "Royaume-Uni", "GB"),
                new Country("canada", "Canada", "CA"),
                new Country("united-states", "Etats-Unis", "US"));
        destinations.stream()
                .filter(country -> !countryRepository.existsByIsoCode(country.getIsoCode()))
                .forEach(countryRepository::save);
    }
}
