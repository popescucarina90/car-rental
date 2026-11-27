package ro.unibuc.carrental.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ro.unibuc.carrental.dto.RentalRequest;
import ro.unibuc.carrental.dto.RentalResponse;
import ro.unibuc.carrental.dto.ReturnRequest;
import ro.unibuc.carrental.model.RentalStatus;
import ro.unibuc.carrental.service.RentalService;

import java.util.List;

@RestController
@RequestMapping("/api")
@Tag(name = "Rentals", description = "F3 - bookings and the rental lifecycle (reserve, cancel, pick up, return)")
public class RentalController {

    private final RentalService rentalService;

    public RentalController(RentalService rentalService) {
        this.rentalService = rentalService;
    }

    @PostMapping("/rentals")
    @Operation(summary = "Book a car",
            description = "Creates a RESERVED rental and calculates its price (BR-02 to BR-06). The car is "
                    + "picked up from its current branch.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Rental created"),
            @ApiResponse(responseCode = "400", description = "Invalid data or business rule broken"),
            @ApiResponse(responseCode = "404", description = "Customer, car, branch or extra not found")})
    public ResponseEntity<RentalResponse> createRental(@Valid @RequestBody RentalRequest request) {
        RentalResponse response = rentalService.createRental(request);
        return ResponseEntity.created(LocationUtils.locationOf(response.id())).body(response);
    }

    @GetMapping("/rentals")
    @Operation(summary = "Get all rentals", description = "Newest first, optionally filtered by status.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "List of rentals"),
            @ApiResponse(responseCode = "400", description = "Unknown status")})
    public ResponseEntity<List<RentalResponse>> getAllRentals(
            @Parameter(description = "Rental status") @RequestParam(required = false) RentalStatus status) {
        return ResponseEntity.ok(rentalService.getAllRentals(status));
    }

    @GetMapping("/rentals/{id}")
    @Operation(summary = "Get a rental by id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Rental found"),
            @ApiResponse(responseCode = "404", description = "Rental not found")})
    public ResponseEntity<RentalResponse> getRental(@Parameter(description = "Rental id", example = "1")
                                                    @PathVariable Long id) {
        return ResponseEntity.ok(rentalService.getRental(id));
    }

    @GetMapping("/customers/{customerId}/rentals")
    @Operation(summary = "Get the rentals of a customer")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "List of rentals"),
            @ApiResponse(responseCode = "404", description = "Customer not found")})
    public ResponseEntity<List<RentalResponse>> getCustomerRentals(
            @Parameter(description = "Customer id", example = "1") @PathVariable Long customerId) {
        return ResponseEntity.ok(rentalService.getCustomerRentals(customerId));
    }

    @PatchMapping("/rentals/{id}/cancel")
    @Operation(summary = "Cancel a rental", description = "Only RESERVED rentals, before the start date (BR-07).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Rental cancelled"),
            @ApiResponse(responseCode = "400", description = "Rental cannot be cancelled"),
            @ApiResponse(responseCode = "404", description = "Rental not found")})
    public ResponseEntity<RentalResponse> cancelRental(@Parameter(description = "Rental id", example = "4")
                                                       @PathVariable Long id) {
        return ResponseEntity.ok(rentalService.cancelRental(id));
    }

    @PatchMapping("/rentals/{id}/pickup")
    @Operation(summary = "Pick up the car",
            description = "Only RESERVED rentals, during the rental period. The rental becomes ACTIVE and the car "
                    + "RENTED (BR-07).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Car picked up"),
            @ApiResponse(responseCode = "400", description = "Car cannot be picked up"),
            @ApiResponse(responseCode = "404", description = "Rental not found")})
    public ResponseEntity<RentalResponse> pickUpCar(@Parameter(description = "Rental id", example = "5")
                                                    @PathVariable Long id) {
        return ResponseEntity.ok(rentalService.pickUpCar(id));
    }

    @PatchMapping("/rentals/{id}/return")
    @Operation(summary = "Return the car",
            description = "Only ACTIVE rentals. Adds a late fee of 150% of the daily rate for each day of delay; "
                    + "the car moves to the return branch (BR-08).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Car returned"),
            @ApiResponse(responseCode = "400", description = "Invalid mileage or rental not ACTIVE"),
            @ApiResponse(responseCode = "404", description = "Rental not found")})
    public ResponseEntity<RentalResponse> returnCar(@Parameter(description = "Rental id", example = "3")
                                                    @PathVariable Long id,
                                                    @Valid @RequestBody ReturnRequest request) {
        return ResponseEntity.ok(rentalService.returnCar(id, request.mileage()));
    }
}
