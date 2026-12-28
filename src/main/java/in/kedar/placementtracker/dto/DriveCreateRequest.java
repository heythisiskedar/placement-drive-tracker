package in.kedar.placementtracker.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record DriveCreateRequest(
        @NotBlank(message = "Company name is required")
        @Size(max = 100, message = "Company name must be at most 100 characters")
        String companyName,

        @NotBlank(message = "Role is required")
        @Size(max = 100, message = "Role must be at most 100 characters")
        String role,

        @NotNull(message = "CTC is required")
        @DecimalMin(value = "0.01", message = "CTC must be greater than 0")
        BigDecimal ctcLpa,

        @NotNull(message = "Minimum CGPA is required")
        @DecimalMin(value = "0.00", message = "Minimum CGPA cannot be negative")
        @DecimalMax(value = "10.00", message = "Minimum CGPA cannot exceed 10.00")
        BigDecimal minCgpa,

        @NotNull(message = "Deadline is required")
        @Future(message = "Deadline must be in the future")
        LocalDateTime deadline
) {}
