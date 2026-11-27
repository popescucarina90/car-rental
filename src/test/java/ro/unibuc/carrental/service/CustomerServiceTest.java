package ro.unibuc.carrental.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ro.unibuc.carrental.TestData;
import ro.unibuc.carrental.dto.CustomerRequest;
import ro.unibuc.carrental.dto.CustomerResponse;
import ro.unibuc.carrental.dto.DrivingLicenseRequest;
import ro.unibuc.carrental.exception.DuplicateResourceException;
import ro.unibuc.carrental.exception.ResourceNotFoundException;
import ro.unibuc.carrental.model.Customer;
import ro.unibuc.carrental.repository.CustomerRepository;
import ro.unibuc.carrental.repository.DrivingLicenseRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @InjectMocks
    private CustomerService customerService;

    @Mock
    private CustomerRepository customerRepository;
    @Mock
    private DrivingLicenseRepository drivingLicenseRepository;

    private final CustomerRequest request = new CustomerRequest("Elena", "Radu", "elena.radu@email.com",
            "0755444555", LocalDate.of(1995, 2, 10),
            new DrivingLicenseRequest("RO9999999", LocalDate.of(2016, 4, 1), LocalDate.of(2034, 4, 1)));

    @Test
    @DisplayName("Register customer - happy flow")
    void registerCustomerHappyFlow() {
        // arrange
        when(customerRepository.existsByEmail(request.email())).thenReturn(false);
        when(drivingLicenseRepository.existsByLicenseNumber("RO9999999")).thenReturn(false);
        when(customerRepository.save(any(Customer.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // act
        CustomerResponse result = customerService.registerCustomer(request);

        // assert
        assertEquals("elena.radu@email.com", result.email());
        assertEquals("RO9999999", result.drivingLicense().licenseNumber());
    }

    @Test
    @DisplayName("Register customer - email already used")
    void registerCustomerDuplicateEmail() {
        // arrange
        when(customerRepository.existsByEmail(request.email())).thenReturn(true);

        // act
        DuplicateResourceException exception = assertThrows(DuplicateResourceException.class,
                () -> customerService.registerCustomer(request));

        // assert
        assertEquals("A customer with email elena.radu@email.com already exists", exception.getMessage());
        verify(customerRepository, never()).save(any());
    }

    @Test
    @DisplayName("Register customer - license number already used")
    void registerCustomerDuplicateLicense() {
        // arrange
        when(customerRepository.existsByEmail(request.email())).thenReturn(false);
        when(drivingLicenseRepository.existsByLicenseNumber("RO9999999")).thenReturn(true);

        // act
        DuplicateResourceException exception = assertThrows(DuplicateResourceException.class,
                () -> customerService.registerCustomer(request));

        // assert
        assertEquals("A driving license with number RO9999999 already exists", exception.getMessage());
        verify(customerRepository, never()).save(any());
    }

    @Test
    @DisplayName("Get all customers")
    void getAllCustomers() {
        // arrange
        when(customerRepository.findAll()).thenReturn(List.of(TestData.customer(1L, LocalDate.of(2030, 1, 1)),
                TestData.customer(2L, LocalDate.of(2030, 1, 1))));

        // act
        List<CustomerResponse> result = customerService.getAllCustomers();

        // assert
        assertEquals(2, result.size());
    }

    @Test
    @DisplayName("Get customer - happy flow")
    void getCustomerHappyFlow() {
        // arrange
        when(customerRepository.findById(1L)).thenReturn(Optional.of(TestData.customer(1L, LocalDate.of(2030, 1, 1))));

        // act
        CustomerResponse result = customerService.getCustomer(1L);

        // assert
        assertEquals(1L, result.id());
        assertEquals("Andrei", result.firstName());
    }

    @Test
    @DisplayName("Get customer - not found")
    void getCustomerNotFound() {
        // arrange
        when(customerRepository.findById(99L)).thenReturn(Optional.empty());

        // act
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
                () -> customerService.getCustomer(99L));

        // assert
        assertEquals("Customer with id 99 was not found", exception.getMessage());
    }
}
