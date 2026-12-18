package com.boursify.country;

public record CountryResponse(Long id, String slug, String name, String isoCode) {

    public static CountryResponse from(Country country) {
        return new CountryResponse(country.getId(), country.getSlug(), country.getName(), country.getIsoCode());
    }
}
