package ro.unibuc.carrental.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import ro.unibuc.carrental.dto.RentalRequest;
import ro.unibuc.carrental.dto.RentalResponse;
import ro.unibuc.carrental.dto.ReturnRequest;
import ro.unibuc.carrental.exception.BusinessRuleException;
import ro.unibuc.carrental.model.RentalStatus;
import ro.unibuc.carrental.service.RentalService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.hamcrest.Matchers.endsWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(RentalController.class)
class RentalControllerTest extends AbstractControllerTest {

    private static final LocalDate START = LocalDate.now().plusDays(1);
    private static final LocalDate END = START.plusDays(8);

    @MockitoBean
    private RentalService rentalService;

    private RentalResponse response(RentalStatus status) {
        return new RentalResponse(5L, 1L, "Andrei Popescu", 1L, "B 101 ABC", "Bucuresti Centru", "Cluj Aeroport",
                START, END, null, List.of("GPS"), status, new BigDecimal("1152.00"), BigDecimal.ZERO);
    }

    @Test
    @DisplayName("POST /api/rentals - created")
    void createRental() throws Exception {
        RentalRequest request = new RentalRequest(1L, 1L, 2L, START, END, List.of(2L));
        when(rentalService.createRental(any(RentalRequest.class))).thenReturn(response(RentalStatus.RESERVED));

        postJson("/api/rentals", request)
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith("/api/rentals/5")))
                .andExpect(jsonPath("$.totalPrice").value(1152.00))
                .andExpect(jsonPath("$.status").value("RESERVED"));
    }

    @Test
    @DisplayName("POST /api/rentals - rental longer than 30 days")
    void createRentalInvalidPeriod() throws Exception {
        RentalRequest request = new RentalRequest(1L, 1L, 2L, START, START.plusDays(31), null);

        postJson("/api/rentals", request)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("endDate must be after startDate and a rental can last at most 30 days"));
    }

    @Test
    @DisplayName("POST /api/rentals - business rule broken")
    void createRentalBusinessRule() throws Exception {
        RentalRequest request = new RentalRequest(1L, 6L, 2L, START, END, null);
        when(rentalService.createRental(any(RentalRequest.class)))
                .thenThrow(new BusinessRuleException("The car is in maintenance and cannot be booked"));

        postJson("/api/rentals", request)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("The car is in maintenance and cannot be booked"));
    }

    @Test
    @DisplayName("GET /api/rentals?status=")
    void getAllRentals() throws Exception {
        when(rentalService.getAllRentals(RentalStatus.ACTIVE)).thenReturn(List.of(response(RentalStatus.ACTIVE)));

        mockMvc.perform(get("/api/rentals").param("status", "ACTIVE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].status").value("ACTIVE"));
    }

    @Test
    @DisplayName("GET /api/rentals/{id}")
    void getRental() throws Exception {
        when(rentalService.getRental(5L)).thenReturn(response(RentalStatus.RESERVED));

        mockMvc.perform(get("/api/rentals/5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customerName").value("Andrei Popescu"));
    }

    @Test
    @DisplayName("GET /api/customers/{id}/rentals")
    void getCustomerRentals() throws Exception {
        when(rentalService.getCustomerRentals(1L)).thenReturn(List.of(response(RentalStatus.RESERVED)));

        mockMvc.perform(get("/api/customers/1/rentals"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    @DisplayName("PATCH /api/rentals/{id}/cancel")
    void cancelRental() throws Exception {
        when(rentalService.cancelRental(5L)).thenReturn(response(RentalStatus.CANCELLED));

        mockMvc.perform(patch("/api/rentals/5/cancel"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));
    }

    @Test
    @DisplayName("PATCH /api/rentals/{id}/pickup")
    void pickUpCar() throws Exception {
        when(rentalService.pickUpCar(5L)).thenReturn(response(RentalStatus.ACTIVE));

        mockMvc.perform(patch("/api/rentals/5/pickup"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test
    @DisplayName("PATCH /api/rentals/{id}/return")
    void returnCar() throws Exception {
        when(rentalService.returnCar(5L, 46000)).thenReturn(response(RentalStatus.COMPLETED));

        patchJson("/api/rentals/5/return", new ReturnRequest(46000))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"));
    }

    @Test
    @DisplayName("PATCH /api/rentals/{id}/return - missing mileage")
    void returnCarMissingMileage() throws Exception {
        patchJson("/api/rentals/5/return", "{}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("mileage: must not be null"));
    }
}
