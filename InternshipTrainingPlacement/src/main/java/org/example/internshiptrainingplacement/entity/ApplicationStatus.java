package org.example.internshiptrainingplacement.entity;

public enum ApplicationStatus {
    APPLIED("applied"),
    PENDING_MENTOR_APPROVAL("pending_mentor_approval"),
    APPROVED_BY_MENTOR("approved_by_mentor"),
    IN_PROGRESS("in_progress"),
    SHORTLISTED("shortlisted"),
    INTERVIEWED("interviewed"),
    SELECTED("selected"),
    PLACED("placed"),
    OFFERED("offered"),
    REJECTED("rejected"),
    WITHDRAWN("withdrawn");

    private final String value;

    ApplicationStatus(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    public boolean isTerminal() {
        return this == REJECTED || this == SELECTED || this == PLACED || this == OFFERED || this == WITHDRAWN;
    }

    public static ApplicationStatus fromValue(String value) {
        for (ApplicationStatus status : values()) {
            if (status.value.equalsIgnoreCase(value)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Unsupported status: " + value);
    }
}
