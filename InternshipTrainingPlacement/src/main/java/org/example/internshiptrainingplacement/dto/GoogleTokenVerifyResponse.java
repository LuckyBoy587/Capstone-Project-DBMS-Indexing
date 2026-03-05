package org.example.internshiptrainingplacement.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GoogleTokenVerifyResponse {
    private String email;
    private String name;
    private String rollNo;
    private String sub;
}
