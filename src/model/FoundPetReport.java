package model;

import java.time.LocalDate;

public final class FoundPetReport {

    private final String species;
    private final String breed;
    private final String color;
    private final String foundLocation;
    private final LocalDate foundDate;
    private final String finderName;
    private final String finderPhone;
    private final String finderEmail;
    private final String description;

    public FoundPetReport(String species, String breed, String color,
            String foundLocation, LocalDate foundDate, String finderName,
            String finderPhone, String finderEmail, String description) {
        this.species = species;
        this.breed = breed;
        this.color = color;
        this.foundLocation = foundLocation;
        this.foundDate = foundDate;
        this.finderName = finderName;
        this.finderPhone = finderPhone;
        this.finderEmail = finderEmail;
        this.description = description;
    }

    public String getSpecies() {
        return species;
    }

    public String getBreed() {
        return breed;
    }

    public String getColor() {
        return color;
    }

    public String getFoundLocation() {
        return foundLocation;
    }

    public LocalDate getFoundDate() {
        return foundDate;
    }

    public String getFinderName() {
        return finderName;
    }

    public String getFinderPhone() {
        return finderPhone;
    }

    public String getFinderEmail() {
        return finderEmail;
    }

    public String getDescription() {
        return description;
    }
}
