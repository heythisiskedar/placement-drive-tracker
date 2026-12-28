package in.kedar.placementtracker.dto;

import in.kedar.placementtracker.entity.ApplicationStatus;
import jakarta.validation.constraints.NotNull;

public record ApplicationStatusUpdate(
        @NotNull(message = "Round status is required")
        ApplicationStatus roundStatus
) {}
