package org.example.internshiptrainingplacement.service;

import java.math.BigDecimal;

public enum AcademicGradePolicy {
    O(90, BigDecimal.valueOf(10.0)),
    A_PLUS(80, BigDecimal.valueOf(9.0)),
    A(70, BigDecimal.valueOf(8.0)),
    B_PLUS(60, BigDecimal.valueOf(7.0)),
    B(55, BigDecimal.valueOf(6.0)),
    C(50, BigDecimal.valueOf(5.0)),
    F(0, BigDecimal.ZERO);

    private final int minMarks;
    private final BigDecimal gradePoint;

    AcademicGradePolicy(int minMarks, BigDecimal gradePoint) {
        this.minMarks = minMarks;
        this.gradePoint = gradePoint;
    }

    public BigDecimal gradePoint() {
        return gradePoint;
    }

    public static BigDecimal toGradePoint(BigDecimal marksOutOf100) {
        if (marksOutOf100 == null) {
            return BigDecimal.ZERO;
        }
        int marks = marksOutOf100.intValue();
        for (AcademicGradePolicy band : values()) {
            if (marks >= band.minMarks) {
                return band.gradePoint;
            }
        }
        return BigDecimal.ZERO;
    }

    public static String policyName() {
        return "DEFAULT_10_POINT_V1";
    }
}