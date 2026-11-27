package ro.unibuc.carrental.dto;

import ro.unibuc.carrental.model.DrivingLicense;

import java.time.LocalDate;

public record DrivingLicenseResponse(Long id, String licenseNumber, LocalDate issueDate, LocalDate expiryDate) {

    public static DrivingLicenseResponse from(DrivingLicense license) {
        return new DrivingLicenseResponse(license.getId(), license.getLicenseNumber(), license.getIssueDate(),
                license.getExpiryDate());
    }
}
