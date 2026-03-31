package org.example.internshiptrainingplacement.entity;

public enum MentorApprovalDecisionStatus {
    PENDING("pending"),
    APPROVED("approved"),
    REJECTED("rejected");

    private final String value;

    MentorApprovalDecisionStatus(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    public static MentorApprovalDecisionStatus fromValue(String value) {
        for (MentorApprovalDecisionStatus status : values()) {
            if (status.value.equalsIgnoreCase(value)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Unsupported mentor decision status: " + value);
    }
}
