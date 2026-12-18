package com.boursify.country;

import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class CountryService {

    private final CountryRepository countryRepository;

    public CountryService(CountryRepository countryRepository) {
        this.countryRepository = countryRepository;
    }

    public List<CountryResponse> findAvailableDestinations() {
        return countryRepository.findAllByEnabledTrueOrderByNameAsc()
                .stream()
                .map(CountryResponse::from)
                .toList();
    }
}
