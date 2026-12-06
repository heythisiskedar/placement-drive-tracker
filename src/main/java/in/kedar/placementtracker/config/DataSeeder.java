package in.kedar.placementtracker.config;

import in.kedar.placementtracker.entity.DriveStatus;
import in.kedar.placementtracker.entity.JobDrive;
import in.kedar.placementtracker.repository.JobDriveRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Component
@Profile("dev")
public class DataSeeder implements CommandLineRunner {

    private final int maxActiveApplications;
    private JobDriveRepository jobDriveRepository;

    public DataSeeder(@Value(value = "${placement.max-active-applications:3}") int maxActiveApplications, JobDriveRepository jobDriveRepository) {
        this.maxActiveApplications = maxActiveApplications;
        this.jobDriveRepository = jobDriveRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        System.out.println("DEV SEEDER: Active | Max active applications cap: " + maxActiveApplications);

        seedIfMissing("Razorpay", "Backend Engineer Intern", new BigDecimal("6.50"), new BigDecimal("7.50"),
                LocalDateTime.now().plusDays(14), DriveStatus.OPEN);

        seedIfMissing("Stripe", "SDE Intern", new BigDecimal("12.00"), new BigDecimal("8.50"),
                LocalDateTime.now().plusDays(21), DriveStatus.OPEN);

        seedIfMissing("TCS Digital", "Software Developer", new BigDecimal("7.00"), new BigDecimal("6.50"),
                LocalDateTime.now().minusDays(2), DriveStatus.CLOSED);
    }

    private void seedIfMissing(
            String companyName,
            String role,
            BigDecimal ctcLpa,
            BigDecimal minCgpa,
            LocalDateTime deadline,
            DriveStatus status
    ) {
        boolean exists = jobDriveRepository.existsByCompanyNameIgnoreCaseAndRoleIgnoreCaseAndIsDeletedFalse(companyName, role);
        if (exists) {
            return;
        }

        JobDrive drive = new JobDrive();
        drive.setCompanyName(companyName);
        drive.setRole(role);
        drive.setCtcLpa(ctcLpa);
        drive.setMinCgpa(minCgpa);
        drive.setDeadline(deadline);
        drive.setStatus(status);
        drive.setDeleted(false);

        jobDriveRepository.save(drive);
    }
}
