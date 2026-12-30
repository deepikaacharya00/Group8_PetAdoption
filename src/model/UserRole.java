package model;

/** The two kinds of PawConnect account. The names are stored in users.role. */
public enum UserRole {
    ADMIN,
    ADOPTER;

    /** Reads a stored role. Anything unrecognised gets the least access. */
    public static UserRole fromDatabase(String value) {
        return value != null && ADMIN.name().equalsIgnoreCase(value.trim()) ? ADMIN : ADOPTER;
    }
}
