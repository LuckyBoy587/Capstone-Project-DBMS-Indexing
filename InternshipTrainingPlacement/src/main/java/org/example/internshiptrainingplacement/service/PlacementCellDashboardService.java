package org.example.internshiptrainingplacement.service;

import org.example.internshiptrainingplacement.dto.PlacementCellDashboardResponse;
import org.example.internshiptrainingplacement.entity.DriveStatus;
import org.example.internshiptrainingplacement.repository.ApplicationRepository;
import org.example.internshiptrainingplacement.repository.CompanyRepository;
import org.example.internshiptrainingplacement.repository.PlacementDriveRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class PlacementCellDashboardService {

    private final PlacementDriveRepository driveRepository;
    private final ApplicationRepository applicationRepository;
    private final CompanyRepository companyRepository;

    public PlacementCellDashboardService(PlacementDriveRepository driveRepository,
                                        ApplicationRepository applicationRepository,
                                        CompanyRepository companyRepository) {
        this.driveRepository = driveRepository;
        this.applicationRepository = applicationRepository;
        this.companyRepository = companyRepository;
    }

    public PlacementCellDashboardResponse getDashboardStats() {
        PlacementCellDashboardResponse response = new PlacementCellDashboardResponse();
        response.setTotalDrives(driveRepository.count());
        response.setPublishedDrives(driveRepository.countByStatus(DriveStatus.PUBLISHED));
        response.setActiveDrives(driveRepository.countByStatus(DriveStatus.IN_PROGRESS) + response.getPublishedDrives());
        response.setTotalApplications(applicationRepository.count());
        response.setSelectedStudents(applicationRepository.countByStatus("SELECTED"));
        response.setRejectedStudents(applicationRepository.countByStatus("REJECTED"));
        response.setTotalCompanies(companyRepository.count());
        return response;
    }
}
