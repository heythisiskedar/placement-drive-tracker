package in.kedar.placementtracker.dto;

import in.kedar.placementtracker.entity.ApplicationStatus;
import in.kedar.placementtracker.entity.DriveApplication;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ApplicationResponse(
        Long id,
        Long driveId,
        String studentRollNo,
        BigDecimal studentCgpa,
        String resumeUrl,
        ApplicationStatus roundStatus,
        LocalDateTime appliedAt
) {
    public static ApplicationResponse from(DriveApplication app) {
        return new ApplicationResponse(
                app.getId(),
                app.getDriveId(),
                app.getStudentRollNo(),
                app.getStudentCgpa(),
                app.getResumeUrl(),
                app.getRoundStatus(),
                app.getAppliedAt()
        );
    }
}
