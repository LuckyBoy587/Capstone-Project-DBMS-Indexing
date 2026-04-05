package org.example.internshiptrainingplacement.entity;

public enum AcademicRecordStatus {
    DRAFT("draft"),
    PUBLISHED("published"),
    LOCKED("locked");

    private final String value;

    AcademicRecordStatus(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    public static AcademicRecordStatus fromValue(String value) {
        if (value == null) {
            throw new IllegalArgumentException("Unsupported academic record status: null");
        }

        String normalized = value.trim().toLowerCase();
        for (AcademicRecordStatus status : values()) {
            if (status.value.equals(normalized)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Unsupported academic record status: " + value);
    }
}
