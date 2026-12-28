package model;

import java.awt.Rectangle;

/** The details shown on one Browse Pets card. */
public final class PetProfile {

    private static final PetProfile[] BROWSE_PETS = {
        new PetProfile("Bruno", "Dog", "Golden Retriever", "2 years", "Male",
                "Friendly", "Playful", new Rectangle(250, 257, 232, 212)),
        new PetProfile("Luna", "Cat", "Tabby Cat", "1 year", "Female",
                "Calm", "Affectionate", new Rectangle(851, 257, 232, 212)),
        new PetProfile("Max", "Dog", "Beagle", "3 years", "Male",
                "Curious", "Loyal", new Rectangle(1459, 257, 232, 212)),
        new PetProfile("Bella", "Dog", "Poodle", "4 years", "Female",
                "Gentle", "Quiet", new Rectangle(245, 660, 213, 195)),
        new PetProfile("Charlie", "Dog", "Labrador", "1 year", "Male",
                "Energetic", "Social", new Rectangle(850, 660, 213, 195)),
        new PetProfile("Daisy", "Cat", "Persian Cat", "2 years", "Female",
                "Independent", "Sweet", new Rectangle(1474, 660, 213, 195))
    };

    private final String name;
    private final String species;
    private final String breed;
    private final String age;
    private final String gender;
    private final String firstTrait;
    private final String secondTrait;
    private final Rectangle photoArea;

    private PetProfile(String name, String species, String breed, String age, String gender,
            String firstTrait, String secondTrait, Rectangle photoArea) {
        this.name = name;
        this.species = species;
        this.breed = breed;
        this.age = age;
        this.gender = gender;
        this.firstTrait = firstTrait;
        this.secondTrait = secondTrait;
        this.photoArea = photoArea;
    }

    /** @return the pet with this name, or null when no card shows it. */
    public static PetProfile find(String name) {
        for (PetProfile pet : BROWSE_PETS) {
            if (pet.name.equals(name)) {
                return pet;
            }
        }
        return null;
    }

    public String getName() {
        return name;
    }

    public String getSpecies() {
        return species;
    }

    public String getBreed() {
        return breed;
    }

    public String getAge() {
        return age;
    }

    public String getGender() {
        return gender;
    }

    public String getFirstTrait() {
        return firstTrait;
    }

    public String getSecondTrait() {
        return secondTrait;
    }

    /** @return where this pet's photo sits inside /images/BrowsePets.png. */
    public Rectangle getPhotoArea() {
        return new Rectangle(photoArea);
    }
}
