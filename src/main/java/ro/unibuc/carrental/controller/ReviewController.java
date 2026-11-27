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
import ro.unibuc.carrental.dto.ReviewRequest;
import ro.unibuc.carrental.dto.ReviewResponse;
import ro.unibuc.carrental.service.ReviewService;

import java.util.List;

@RestController
@RequestMapping("/api")
@Tag(name = "Reviews", description = "F5 - reviews of paid rentals")
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @PostMapping("/rentals/{rentalId}/review")
    @Operation(summary = "Review a rental", description = "Only paid rentals, one review per rental (BR-10).")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Review added"),
            @ApiResponse(responseCode = "400", description = "Invalid data or rental not paid"),
            @ApiResponse(responseCode = "404", description = "Rental not found"),
            @ApiResponse(responseCode = "409", description = "Rental already reviewed")})
    public ResponseEntity<ReviewResponse> addReview(@Parameter(description = "Rental id", example = "1")
                                                    @PathVariable Long rentalId,
                                                    @Valid @RequestBody ReviewRequest request) {
        return ResponseEntity.created(LocationUtils.currentLocation())
                .body(reviewService.addReview(rentalId, request));
    }

    @GetMapping("/rentals/{rentalId}/review")
    @Operation(summary = "Get the review of a rental")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Review found"),
            @ApiResponse(responseCode = "404", description = "Rental not found or not reviewed")})
    public ResponseEntity<ReviewResponse> getReview(@Parameter(description = "Rental id", example = "1")
                                                    @PathVariable Long rentalId) {
        return ResponseEntity.ok(reviewService.getReview(rentalId));
    }

    @GetMapping("/cars/{carId}/reviews")
    @Operation(summary = "Get the reviews of a car")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "List of reviews"),
            @ApiResponse(responseCode = "404", description = "Car not found")})
    public ResponseEntity<List<ReviewResponse>> getCarReviews(@Parameter(description = "Car id", example = "4")
                                                              @PathVariable Long carId) {
        return ResponseEntity.ok(reviewService.getCarReviews(carId));
    }
}
