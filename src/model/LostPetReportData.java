package model;

import java.time.LocalDate;

public final class LostPetReportData {

    private final String petName;
    private final String species;
    private final String breed;
    private final String color;
    private final String lastSeenLocation;
    private final LocalDate lastSeenDate;
    private final String reporterName;
    private final String reporterPhone;
    private final String reporterEmail;
    private final String description;

    public LostPetReportData(String petName, String species, String breed,
            String color, String lastSeenLocation, LocalDate lastSeenDate,
            String reporterName, String reporterPhone, String reporterEmail,
            String description, String photoPath) {
        this.petName = petName;
        this.species = species;
        this.breed = breed;
        this.color = color;
        this.lastSeenLocation = lastSeenLocation;
        this.lastSeenDate = lastSeenDate;
        this.reporterName = reporterName;
        this.reporterPhone = reporterPhone;
        this.reporterEmail = reporterEmail;
        this.description = description;
    }

    public String getPetName() {
        return petName;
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

    public String getLastSeenLocation() {
        return lastSeenLocation;
    }

    public LocalDate getLastSeenDate() {
        return lastSeenDate;
    }

    public String getReporterName() {
        return reporterName;
    }

    public String getReporterPhone() {
        return reporterPhone;
    }

    public String getReporterEmail() {
        return reporterEmail;
    }

    public String getDescription() {
        return description;
    }
}
