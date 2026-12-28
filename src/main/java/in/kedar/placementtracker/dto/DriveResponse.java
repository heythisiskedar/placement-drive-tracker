package in.kedar.placementtracker.dto;

import in.kedar.placementtracker.entity.DriveStatus;
import in.kedar.placementtracker.entity.JobDrive;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record DriveResponse(
        Long id,
        String companyName,
        String role,
        BigDecimal ctcLpa,
        BigDecimal minCgpa,
        LocalDateTime deadline,
        DriveStatus status,
        LocalDateTime createdAt
) {
    public static DriveResponse from(JobDrive drive) {
        return new DriveResponse(
                drive.getId(),
                drive.getCompanyName(),
                drive.getRole(),
                drive.getCtcLpa(),
                drive.getMinCgpa(),
                drive.getDeadline(),
                drive.getStatus(),
                drive.getCreatedAt()
        );
    }
}
