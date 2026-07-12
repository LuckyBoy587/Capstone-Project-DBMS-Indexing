package org.example.internshiptrainingplacement.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class StudentRegisterRequest {
    private String githubCode;
    private String googleToken;
    private String fullName;
    private String phone;
    private String collegeRollNo;
    private String department;
    private Integer yearOfStudy;
    private Integer graduationYear;
    private BigDecimal cgpa;
    private String redirectUri;
}
