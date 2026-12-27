package in.kedar.placementtracker.service;

import in.kedar.placementtracker.notification.NotificationSender;
import in.kedar.placementtracker.repository.DriveApplicationRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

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
}
