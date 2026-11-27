package ro.unibuc.carrental.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import ro.unibuc.carrental.model.DrivingLicense;
import ro.unibuc.carrental.validation.AtLeastYearsAgo;

import java.time.LocalDate;

public record DrivingLicenseRequest(
        @NotBlank @Size(max = 20) @Schema(example = "RO9999999") String licenseNumber,
        @NotNull @AtLeastYearsAgo(value = 2, message = "the driving license must be held for at least 2 years")
        @Schema(example = "2016-04-01") LocalDate issueDate,
        @NotNull @Future(message = "the driving license is expired")
        @Schema(example = "2034-04-01") LocalDate expiryDate) {

    public DrivingLicense toEntity() {
        DrivingLicense license = new DrivingLicense();
        license.setLicenseNumber(licenseNumber);
        license.setIssueDate(issueDate);
        license.setExpiryDate(expiryDate);
        return license;
    }
}
