package ro.unibuc.carrental.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import ro.unibuc.carrental.dto.PaymentRequest;
import ro.unibuc.carrental.dto.PaymentResponse;
import ro.unibuc.carrental.exception.ResourceNotFoundException;
import ro.unibuc.carrental.model.PaymentMethod;
import ro.unibuc.carrental.service.PaymentService;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.hamcrest.Matchers.endsWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PaymentController.class)
class PaymentControllerTest extends AbstractControllerTest {

    @MockitoBean
    private PaymentService paymentService;

    private final PaymentResponse response = new PaymentResponse(2L, 3L, new BigDecimal("1810.00"),
            PaymentMethod.CASH, LocalDate.of(2026, 11, 11));

    @Test
    @DisplayName("POST /api/rentals/{id}/payment - created")
    void payRental() throws Exception {
        PaymentRequest request = new PaymentRequest(new BigDecimal("1810.00"), PaymentMethod.CASH);
        when(paymentService.payRental(eq(3L), any(PaymentRequest.class))).thenReturn(response);

        postJson("/api/rentals/3/payment", request)
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith("/api/rentals/3/payment")))
                .andExpect(jsonPath("$.rentalId").value(3))
                .andExpect(jsonPath("$.method").value("CASH"));
    }

    @Test
    @DisplayName("POST /api/rentals/{id}/payment - unknown payment method")
    void payRentalInvalidMethod() throws Exception {
        postJson("/api/rentals/3/payment", "{\"amount\": 1810.00, \"method\": \"CRYPTO\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Request body is missing or has an invalid format"));
    }

    @Test
    @DisplayName("GET /api/rentals/{id}/payment")
    void getPayment() throws Exception {
        when(paymentService.getPayment(3L)).thenReturn(response);

        mockMvc.perform(get("/api/rentals/3/payment"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.amount").value(1810.00));
    }

    @Test
    @DisplayName("GET /api/rentals/{id}/payment - no payment")
    void getPaymentNotFound() throws Exception {
        when(paymentService.getPayment(2L)).thenThrow(new ResourceNotFoundException("Rental 2 has no payment"));

        mockMvc.perform(get("/api/rentals/2/payment"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Rental 2 has no payment"));
    }
}
