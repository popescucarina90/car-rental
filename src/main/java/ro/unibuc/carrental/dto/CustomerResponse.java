package ro.unibuc.carrental.dto;

import ro.unibuc.carrental.model.Customer;

import java.time.LocalDate;

public record CustomerResponse(Long id, String firstName, String lastName, String email, String phone,
                               LocalDate birthDate, DrivingLicenseResponse drivingLicense) {

    public static CustomerResponse from(Customer customer) {
        return new CustomerResponse(customer.getId(), customer.getFirstName(), customer.getLastName(),
                customer.getEmail(), customer.getPhone(), customer.getBirthDate(),
                DrivingLicenseResponse.from(customer.getDrivingLicense()));
    }
}
