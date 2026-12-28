package in.kedar.placementtracker.dto;

import jakarta.validation.constraints.*;
import org.hibernate.validator.constraints.URL;

import java.math.BigDecimal;

public record ApplicationCreateRequest(
        @NotBlank
        @Size(max = 30)
        String studentRollNo,

        @NotNull
        @DecimalMin("0.00")
        @DecimalMax("10.00")
        BigDecimal studentCgpa,

        @NotBlank
        @URL(message = "Resume URL must be a valid HTTP/HTTPS URL")
        String resumeUrl
) {}
