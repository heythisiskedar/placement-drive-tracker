package in.kedar.placementtracker.service;

import in.kedar.placementtracker.entity.DriveStatus;
import in.kedar.placementtracker.entity.JobDrive;
import in.kedar.placementtracker.exception.ResourceNotFoundException;
import in.kedar.placementtracker.repository.JobDriveRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
public class JobDriveService {

    private final JobDriveRepository jobDriveRepository;

    public JobDriveService(JobDriveRepository jobDriveRepository) {
        this.jobDriveRepository = jobDriveRepository;
    }

    public List<JobDrive> getAllDrives(BigDecimal maxMinCgpa) {
        if (maxMinCgpa != null) {
            return jobDriveRepository.findByIsDeletedFalseAndMinCgpaLessThanEqual(maxMinCgpa);
        }
        return jobDriveRepository.findByIsDeletedFalse();
    }

    public JobDrive getActiveDriveOrThrow(Long driveId) {
        Optional<JobDrive> optionalJobDrive = jobDriveRepository.findByIdAndIsDeletedFalse(driveId);

        if (optionalJobDrive.isEmpty()) {
            throw new ResourceNotFoundException("Active job drive not found with id: " + driveId);
        }

        return optionalJobDrive.get();
    }

    public JobDrive createDrive(JobDrive drive) {
        drive.setDeleted(false);

        if (drive.getStatus() == null) {
            drive.setStatus(DriveStatus.OPEN);
        }

        return jobDriveRepository.save(drive);
    }

    public void softDeleteDrive(Long driveId) {
        JobDrive drive = getActiveDriveOrThrow(driveId);

        drive.setDeleted(true);
        drive.setStatus(DriveStatus.CLOSED);

        jobDriveRepository.save(drive);
    }
}
