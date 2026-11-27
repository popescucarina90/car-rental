package ro.unibuc.carrental.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import ro.unibuc.carrental.model.Customer;
import ro.unibuc.carrental.validation.AtLeastYearsAgo;

import java.time.LocalDate;

public record CustomerRequest(
        @NotBlank @Size(max = 50) @Schema(example = "Elena") String firstName,
        @NotBlank @Size(max = 50) @Schema(example = "Radu") String lastName,
        @NotBlank @Email @Size(max = 100) @Schema(example = "elena.radu@email.com") String email,
        @NotBlank @Pattern(regexp = "^07\\d{8}$", message = "must be a Romanian mobile number, e.g. 0722123456")
        @Schema(example = "0755444555") String phone,
        @NotNull @AtLeastYearsAgo(value = 21, message = "the customer must be at least 21 years old")
        @Schema(example = "1995-02-10") LocalDate birthDate,
        @NotNull @Valid DrivingLicenseRequest drivingLicense) {

    public Customer toEntity() {
        Customer customer = new Customer();
        customer.setFirstName(firstName);
        customer.setLastName(lastName);
        customer.setEmail(email);
        customer.setPhone(phone);
        customer.setBirthDate(birthDate);
        customer.setDrivingLicense(drivingLicense.toEntity());
        return customer;
    }
}
