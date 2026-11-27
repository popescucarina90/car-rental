package ro.unibuc.carrental.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.unibuc.carrental.dto.CustomerRequest;
import ro.unibuc.carrental.dto.CustomerResponse;
import ro.unibuc.carrental.exception.DuplicateResourceException;
import ro.unibuc.carrental.exception.ResourceNotFoundException;
import ro.unibuc.carrental.model.Customer;
import ro.unibuc.carrental.repository.CustomerRepository;
import ro.unibuc.carrental.repository.DrivingLicenseRepository;

import java.util.List;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final DrivingLicenseRepository drivingLicenseRepository;

    public CustomerService(CustomerRepository customerRepository,
                           DrivingLicenseRepository drivingLicenseRepository) {
        this.customerRepository = customerRepository;
        this.drivingLicenseRepository = drivingLicenseRepository;
    }

    // BR-01: age and license age are validated on the request, uniqueness is checked here
    @Transactional
    public CustomerResponse registerCustomer(CustomerRequest request) {
        if (customerRepository.existsByEmail(request.email())) {
            throw new DuplicateResourceException("A customer with email " + request.email() + " already exists");
        }
        String licenseNumber = request.drivingLicense().licenseNumber();
        if (drivingLicenseRepository.existsByLicenseNumber(licenseNumber)) {
            throw new DuplicateResourceException("A driving license with number " + licenseNumber
                    + " already exists");
        }
        return CustomerResponse.from(customerRepository.save(request.toEntity()));
    }

    @Transactional(readOnly = true)
    public List<CustomerResponse> getAllCustomers() {
        return customerRepository.findAll().stream()
                .map(CustomerResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public CustomerResponse getCustomer(Long id) {
        return CustomerResponse.from(findCustomerById(id));
    }

    public Customer findCustomerById(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", id));
    }
}
