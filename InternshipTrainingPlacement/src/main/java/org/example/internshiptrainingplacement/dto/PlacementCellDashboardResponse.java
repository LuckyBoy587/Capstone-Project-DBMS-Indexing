package org.example.internshiptrainingplacement.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PlacementCellDashboardResponse {
    private long totalDrives;
    private long publishedDrives;
    private long activeDrives;
    private long totalApplications;
    private long selectedStudents;
    private long rejectedStudents;
    private long totalCompanies;
}
