package in.kedar.placementtracker.service;

import in.kedar.placementtracker.entity.ApplicationStatus;
import in.kedar.placementtracker.entity.DriveApplication;
import in.kedar.placementtracker.entity.DriveStatus;
import in.kedar.placementtracker.entity.JobDrive;
import in.kedar.placementtracker.exception.BusinessRuleException;
import in.kedar.placementtracker.exception.DuplicateApplicationException;
import in.kedar.placementtracker.exception.EligibilityException;
import in.kedar.placementtracker.exception.ResourceNotFoundException;
import in.kedar.placementtracker.notification.NotificationSender;
import in.kedar.placementtracker.repository.DriveApplicationRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ApplicationService {

    private final DriveApplicationRepository driveApplicationRepository;
    private final JobDriveService jobDriveService;
    private final NotificationSender notificationSender;
    private final int maxActiveApplications;

    public ApplicationService(DriveApplicationRepository driveApplicationRepository,
                              JobDriveService jobDriveService,
                              NotificationSender notificationSender,
                              @Value("${placement.max-active-applications:3}") int maxActiveApplications
    ) {
        this.driveApplicationRepository = driveApplicationRepository;
        this.jobDriveService = jobDriveService;
        this.notificationSender = notificationSender;
        this.maxActiveApplications = maxActiveApplications;
    }

    @PostConstruct
    private void logStartupRule() {
        System.out.println("ApplicationService initialized | Max active applications per student: " + maxActiveApplications);
    }

    public DriveApplication submitApplication(Long driveId,
                                              String studentRollNo,
                                              BigDecimal studentCgpa,
                                              String resumeUrl) {
        JobDrive drive = jobDriveService.getActiveDriveOrThrow(driveId);

        if (drive.getStatus() != DriveStatus.OPEN || drive.getDeadline().isBefore(LocalDateTime.now())) {
            throw new BusinessRuleException("Applications are closed for drive id: " + driveId);
        }

        if (driveApplicationRepository.existsByDriveIdAndStudentRollNoIgnoreCase(driveId, studentRollNo)) {
            throw new DuplicateApplicationException(
                    "Student " + studentRollNo + " already applied to drive " + driveId
            );
        }

        if (studentCgpa.compareTo(drive.getMinCgpa()) < 0) {
            throw new EligibilityException(
                    "CGPA " + studentCgpa + " does not meet minimum requirement " + drive.getMinCgpa()
            );
        }

        List<ApplicationStatus> activeStatuses = List.of(
                ApplicationStatus.APPLIED,
                ApplicationStatus.SHORTLISTED
        );
        long activeCount = driveApplicationRepository.countByStudentRollNoIgnoreCaseAndRoundStatusIn(
                studentRollNo,
                activeStatuses
        );
        if (activeCount >= maxActiveApplications) {
            throw new BusinessRuleException(
                    "Active application limit (" + maxActiveApplications + ") reached for " + studentRollNo
            );
        }

        DriveApplication application = new DriveApplication();
        application.setDriveId(driveId);
        application.setStudentRollNo(studentRollNo);
        application.setStudentCgpa(studentCgpa);
        application.setResumeUrl(resumeUrl);
        application.setRoundStatus(ApplicationStatus.APPLIED);

        DriveApplication saved = driveApplicationRepository.save(application);
        notificationSender.send(
                studentRollNo,
                "Applied to " + drive.getCompanyName() + " (" + drive.getRole() + ")"
        );
        return saved;
    }

    public List<DriveApplication> getApplicationsByRollNo(String rollNo) {
        return driveApplicationRepository.findByStudentRollNo(rollNo);
    }

    public DriveApplication updateApplicationStatus(Long applicationId, ApplicationStatus newStatus) {
        DriveApplication application = driveApplicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found with id: " + applicationId));

        ApplicationStatus current = application.getRoundStatus();
        if (current == ApplicationStatus.REJECTED || current == ApplicationStatus.SELECTED) {
            throw new BusinessRuleException("Cannot modify final status: " + current);
        }

        application.setRoundStatus(newStatus);
        DriveApplication saved = driveApplicationRepository.save(application);
        notificationSender.send(
                saved.getStudentRollNo(),
                "Application #" + saved.getId() + " status updated to " + saved.getRoundStatus()
        );
        return saved;
    }
}
