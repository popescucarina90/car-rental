package ro.unibuc.carrental.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ro.unibuc.carrental.TestData;
import ro.unibuc.carrental.dto.ReviewRequest;
import ro.unibuc.carrental.dto.ReviewResponse;
import ro.unibuc.carrental.exception.BusinessRuleException;
import ro.unibuc.carrental.exception.DuplicateResourceException;
import ro.unibuc.carrental.exception.ResourceNotFoundException;
import ro.unibuc.carrental.model.Car;
import ro.unibuc.carrental.model.CarStatus;
import ro.unibuc.carrental.model.Rental;
import ro.unibuc.carrental.model.RentalStatus;
import ro.unibuc.carrental.model.Review;
import ro.unibuc.carrental.repository.ReviewRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static ro.unibuc.carrental.TestData.TODAY;

@ExtendWith(MockitoExtension.class)
class ReviewServiceTest {

    private ReviewService reviewService;

    @Mock
    private ReviewRepository reviewRepository;
    @Mock
    private RentalService rentalService;
    @Mock
    private PaymentService paymentService;
    @Mock
    private FleetService fleetService;

    private Car car;
    private Rental rental;
    private final ReviewRequest request = new ReviewRequest(5, "Very good");

    @BeforeEach
    void setUp() {
        reviewService = new ReviewService(reviewRepository, rentalService, paymentService, fleetService,
                TestData.FIXED_CLOCK);
        car = TestData.car(1L, TestData.branch(1L), "150.00", CarStatus.AVAILABLE);
        rental = TestData.rental(1L, TestData.customer(1L, LocalDate.of(2030, 1, 1)), car, RentalStatus.COMPLETED,
                TODAY.minusDays(5), TODAY.minusDays(1));
    }

    @Test
    @DisplayName("Add review - happy flow")
    void addReviewHappyFlow() {
        // arrange
        when(rentalService.findRentalById(1L)).thenReturn(rental);
        when(paymentService.isPaid(1L)).thenReturn(true);
        when(reviewRepository.existsByRentalId(1L)).thenReturn(false);
        when(reviewRepository.save(any(Review.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // act
        ReviewResponse result = reviewService.addReview(1L, request);

        // assert
        assertEquals(5, result.rating());
        assertEquals("Andrei Popescu", result.customerName());
        assertEquals(TODAY, result.reviewDate());
    }

    @Test
    @DisplayName("Add review - rental is not paid")
    void addReviewNotPaid() {
        // arrange
        when(rentalService.findRentalById(1L)).thenReturn(rental);
        when(paymentService.isPaid(1L)).thenReturn(false);

        // act
        BusinessRuleException exception = assertThrows(BusinessRuleException.class,
                () -> reviewService.addReview(1L, request));

        // assert
        assertEquals("Only paid rentals can be reviewed", exception.getMessage());
        verify(reviewRepository, never()).save(any());
    }

    @Test
    @DisplayName("Add review - rental already reviewed")
    void addReviewDuplicate() {
        // arrange
        when(rentalService.findRentalById(1L)).thenReturn(rental);
        when(paymentService.isPaid(1L)).thenReturn(true);
        when(reviewRepository.existsByRentalId(1L)).thenReturn(true);

        // act
        DuplicateResourceException exception = assertThrows(DuplicateResourceException.class,
                () -> reviewService.addReview(1L, request));

        // assert
        assertEquals("Rental 1 already has a review", exception.getMessage());
    }

    @Test
    @DisplayName("Get review - happy flow")
    void getReviewHappyFlow() {
        // arrange
        Review review = new Review();
        review.setRental(rental);
        review.setRating(5);
        review.setReviewDate(TODAY);
        when(rentalService.findRentalById(1L)).thenReturn(rental);
        when(reviewRepository.findByRentalId(1L)).thenReturn(Optional.of(review));

        // act
        ReviewResponse result = reviewService.getReview(1L);

        // assert
        assertEquals(5, result.rating());
        assertEquals(1L, result.rentalId());
    }

    @Test
    @DisplayName("Get review - rental has no review")
    void getReviewNotFound() {
        // arrange
        when(rentalService.findRentalById(1L)).thenReturn(rental);
        when(reviewRepository.findByRentalId(1L)).thenReturn(Optional.empty());

        // act
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
                () -> reviewService.getReview(1L));

        // assert
        assertEquals("Rental 1 has no review", exception.getMessage());
    }

    @Test
    @DisplayName("Get car reviews")
    void getCarReviews() {
        // arrange
        Review review = new Review();
        review.setRental(rental);
        review.setRating(4);
        review.setReviewDate(TODAY);
        when(fleetService.findCarById(1L)).thenReturn(car);
        when(reviewRepository.findByCarId(1L)).thenReturn(List.of(review));

        // act
        List<ReviewResponse> result = reviewService.getCarReviews(1L);

        // assert
        assertEquals(1, result.size());
        assertEquals(4, result.get(0).rating());
    }
}
