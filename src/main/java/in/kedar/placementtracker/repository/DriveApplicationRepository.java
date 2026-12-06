package in.kedar.placementtracker.repository;

import in.kedar.placementtracker.entity.ApplicationStatus;
import in.kedar.placementtracker.entity.DriveApplication;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DriveApplicationRepository extends JpaRepository<DriveApplication, Long> {

    List<DriveApplication> findByStudentRollNo(String studentRollNo);

    boolean existsByDriveIdAndStudentRollNoIgnoreCase(Long driveId, String studentRollNo);

    long countByStudentRollNoIgnoreCaseAndRoundStatusIn(String studentRollNo, List<ApplicationStatus> statuses);
}
