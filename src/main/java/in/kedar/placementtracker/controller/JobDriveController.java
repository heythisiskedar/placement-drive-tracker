package in.kedar.placementtracker.controller;

import in.kedar.placementtracker.dto.DriveCreateRequest;
import in.kedar.placementtracker.dto.DriveResponse;
import in.kedar.placementtracker.entity.JobDrive;
import in.kedar.placementtracker.service.JobDriveService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/drives")
public class JobDriveController {

    private final JobDriveService jobDriveService;

    public JobDriveController(JobDriveService jobDriveService) {
        this.jobDriveService = jobDriveService;
    }

    @PostMapping
    public ResponseEntity<DriveResponse> createDrive(@Valid @RequestBody DriveCreateRequest request) {
        JobDrive drive = new JobDrive();
        drive.setCompanyName(request.companyName());
        drive.setRole(request.role());
        drive.setCtcLpa(request.ctcLpa());
        drive.setMinCgpa(request.minCgpa());
        drive.setDeadline(request.deadline());

        JobDrive saved = jobDriveService.createDrive(drive);
        return ResponseEntity.status(HttpStatus.CREATED).body(DriveResponse.from(saved));
    }

    @GetMapping
    public ResponseEntity<List<DriveResponse>> getDrives(
            @RequestParam(required = false) BigDecimal maxMinCgpa
    ) {
        List<DriveResponse> drives = jobDriveService.getAllDrives(maxMinCgpa)
                .stream()
                .map(DriveResponse::from)
                .toList();
        return ResponseEntity.ok(drives);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DriveResponse> getDrive(@PathVariable Long id) {
        JobDrive drive = jobDriveService.getActiveDriveOrThrow(id);
        return ResponseEntity.ok(DriveResponse.from(drive));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDrive(@PathVariable Long id) {
        jobDriveService.softDeleteDrive(id);
        return ResponseEntity.noContent().build();
    }
}
