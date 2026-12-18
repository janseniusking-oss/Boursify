package com.boursify.country;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "countries")
public class Country {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 80)
    private String slug;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(nullable = false, unique = true, length = 2)
    private String isoCode;

    @Column(nullable = false)
    private boolean enabled = true;

    protected Country() {
    }

    public Country(String slug, String name, String isoCode) {
        this.slug = slug;
        this.name = name;
        this.isoCode = isoCode;
        this.enabled = true;
    }

    public Long getId() {
        return id;
    }

    public String getSlug() {
        return slug;
    }

    public String getName() {
        return name;
    }

    public String getIsoCode() {
        return isoCode;
    }

    public boolean isEnabled() {
        return enabled;
    }
}
