package ro.unibuc.carrental.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ro.unibuc.carrental.dto.PaymentRequest;
import ro.unibuc.carrental.dto.PaymentResponse;
import ro.unibuc.carrental.service.PaymentService;

@RestController
@RequestMapping("/api/rentals/{rentalId}/payment")
@Tag(name = "Payments", description = "F4 - payment of completed rentals")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping
    @Operation(summary = "Pay a rental",
            description = "Only COMPLETED rentals, once, with the exact total price (BR-09).")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Payment registered"),
            @ApiResponse(responseCode = "400", description = "Invalid data, rental not completed or wrong amount"),
            @ApiResponse(responseCode = "404", description = "Rental not found"),
            @ApiResponse(responseCode = "409", description = "Rental already paid")})
    public ResponseEntity<PaymentResponse> payRental(@Parameter(description = "Rental id", example = "2")
                                                     @PathVariable Long rentalId,
                                                     @Valid @RequestBody PaymentRequest request) {
        return ResponseEntity.created(LocationUtils.currentLocation())
                .body(paymentService.payRental(rentalId, request));
    }

    @GetMapping
    @Operation(summary = "Get the payment of a rental")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Payment found"),
            @ApiResponse(responseCode = "404", description = "Rental not found or not paid")})
    public ResponseEntity<PaymentResponse> getPayment(@Parameter(description = "Rental id", example = "1")
                                                      @PathVariable Long rentalId) {
        return ResponseEntity.ok(paymentService.getPayment(rentalId));
    }
}
