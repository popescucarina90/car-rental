package ro.unibuc.carrental.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import ro.unibuc.carrental.dto.CustomerRequest;
import ro.unibuc.carrental.dto.CustomerResponse;
import ro.unibuc.carrental.dto.DrivingLicenseRequest;
import ro.unibuc.carrental.dto.DrivingLicenseResponse;
import ro.unibuc.carrental.exception.DuplicateResourceException;
import ro.unibuc.carrental.exception.ResourceNotFoundException;
import ro.unibuc.carrental.service.CustomerService;

import java.time.LocalDate;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.endsWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CustomerController.class)
class CustomerControllerTest extends AbstractControllerTest {

    @MockitoBean
    private CustomerService customerService;

    private final CustomerRequest request = new CustomerRequest("Elena", "Radu", "elena.radu@email.com",
            "0755444555", LocalDate.of(1995, 2, 10),
            new DrivingLicenseRequest("RO9999999", LocalDate.of(2016, 4, 1), LocalDate.of(2034, 4, 1)));

    private final CustomerResponse response = new CustomerResponse(1L, "Elena", "Radu", "elena.radu@email.com",
            "0755444555", LocalDate.of(1995, 2, 10),
            new DrivingLicenseResponse(1L, "RO9999999", LocalDate.of(2016, 4, 1), LocalDate.of(2034, 4, 1)));

    @Test
    @DisplayName("POST /api/customers - created")
    void registerCustomer() throws Exception {
        when(customerService.registerCustomer(any(CustomerRequest.class))).thenReturn(response);

        postJson("/api/customers", request)
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith("/api/customers/1")))
                .andExpect(jsonPath("$.email").value("elena.radu@email.com"))
                .andExpect(jsonPath("$.drivingLicense.licenseNumber").value("RO9999999"));
    }

    @Test
    @DisplayName("POST /api/customers - invalid data")
    void registerCustomerInvalid() throws Exception {
        CustomerRequest invalid = new CustomerRequest("Elena", "Radu", "not-an-email", "123",
                LocalDate.now().minusYears(18), request.drivingLicense());

        postJson("/api/customers", invalid)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message",
                        containsString("birthDate: the customer must be at least 21 years old")))
                .andExpect(jsonPath("$.message", containsString("email: must be a well-formed email address")))
                .andExpect(jsonPath("$.message", containsString("phone: must be a Romanian mobile number")));
    }

    @Test
    @DisplayName("POST /api/customers - email already used")
    void registerCustomerDuplicate() throws Exception {
        when(customerService.registerCustomer(any(CustomerRequest.class)))
                .thenThrow(new DuplicateResourceException("A customer with email elena.radu@email.com already exists"));

        postJson("/api/customers", request)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.path").value("/api/customers"));
    }

    @Test
    @DisplayName("GET /api/customers")
    void getAllCustomers() throws Exception {
        when(customerService.getAllCustomers()).thenReturn(List.of(response));

        mockMvc.perform(get("/api/customers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    @DisplayName("GET /api/customers/{id}")
    void getCustomer() throws Exception {
        when(customerService.getCustomer(1L)).thenReturn(response);

        mockMvc.perform(get("/api/customers/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Elena"));
    }

    @Test
    @DisplayName("GET /api/customers/{id} - not found")
    void getCustomerNotFound() throws Exception {
        when(customerService.getCustomer(99L)).thenThrow(new ResourceNotFoundException("Customer", 99L));

        mockMvc.perform(get("/api/customers/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Customer with id 99 was not found"));
    }
}
