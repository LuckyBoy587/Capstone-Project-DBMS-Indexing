package org.example.internshiptrainingplacement.entity;

public enum AcademicSubjectType {
    THEORY,
    PRACTICAL,
    THEORY_PRACTICAL;

    public static AcademicSubjectType fromValue(String value) {
        if (value == null) {
            throw new IllegalArgumentException("Subject type is required");
        }

        String normalized = value.trim().toUpperCase().replace('-', '_').replace(' ', '_');
        for (AcademicSubjectType type : values()) {
            if (type.name().equals(normalized)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unsupported subject type: " + value);
    }
}
