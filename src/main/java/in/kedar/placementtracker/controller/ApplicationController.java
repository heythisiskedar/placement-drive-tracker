package in.kedar.placementtracker.controller;

import in.kedar.placementtracker.dto.ApplicationCreateRequest;
import in.kedar.placementtracker.dto.ApplicationResponse;
import in.kedar.placementtracker.dto.ApplicationStatusUpdate;
import in.kedar.placementtracker.entity.DriveApplication;
import in.kedar.placementtracker.service.ApplicationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class ApplicationController {

    private final ApplicationService applicationService;

    public ApplicationController(ApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    @PostMapping("/api/drives/{driveId}/applications")
    public ResponseEntity<ApplicationResponse> submitApplication(
            @PathVariable Long driveId,
            @Valid @RequestBody ApplicationCreateRequest request
    ) {
        DriveApplication saved = applicationService.submitApplication(
                driveId,
                request.studentRollNo(),
                request.studentCgpa(),
                request.resumeUrl()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(ApplicationResponse.from(saved));
    }

    @GetMapping("/api/applications")
    public ResponseEntity<List<ApplicationResponse>> getApplicationsByRollNo(
            @RequestParam String rollNo
    ) {
        List<ApplicationResponse> apps = applicationService.getApplicationsByRollNo(rollNo)
                .stream()
                .map(ApplicationResponse::from)
                .toList();
        return ResponseEntity.ok(apps);
    }

    @PatchMapping("/api/applications/{id}/status")
    public ResponseEntity<ApplicationResponse> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody ApplicationStatusUpdate request
    ) {
        DriveApplication updated = applicationService.updateApplicationStatus(id, request.roundStatus());
        return ResponseEntity.ok(ApplicationResponse.from(updated));
    }
}
