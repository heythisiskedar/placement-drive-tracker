package in.kedar.placementtracker.repository;

import in.kedar.placementtracker.entity.JobDrive;
import org.springframework.data.jpa.repository.JpaRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

//@Repository
public interface JobDriveRepository extends JpaRepository<JobDrive, Long> {

    List<JobDrive> findByIsDeletedFalse();

    List<JobDrive> findByIsDeletedFalseAndMinCgpaLessThanEqual(BigDecimal maxMinCgpa);

    Optional<JobDrive> findByIdAndIsDeletedFalse(Long id);

    boolean existsByCompanyNameIgnoreCaseAndRoleIgnoreCaseAndIsDeletedFalse(String companyName, String role);
}
