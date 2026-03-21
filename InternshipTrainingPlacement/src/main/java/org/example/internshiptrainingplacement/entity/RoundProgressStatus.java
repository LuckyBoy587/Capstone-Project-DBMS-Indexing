package org.example.internshiptrainingplacement.entity;

public enum RoundProgressStatus {
    IN_REVIEW("in_review"),
    CLEARED("cleared"),
    REJECTED("rejected");

    private final String value;

    RoundProgressStatus(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    public static RoundProgressStatus fromValue(String value) {
        if (value == null) {
            throw new IllegalArgumentException("Unsupported status: null");
        }

        String normalized = value.trim().toLowerCase().replace('-', '_');
        for (RoundProgressStatus status : values()) {
            if (status.value.equalsIgnoreCase(normalized)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Unsupported status: " + value);
    }
}