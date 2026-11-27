package ro.unibuc.carrental.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.unibuc.carrental.dto.ReviewRequest;
import ro.unibuc.carrental.dto.ReviewResponse;
import ro.unibuc.carrental.exception.BusinessRuleException;
import ro.unibuc.carrental.exception.DuplicateResourceException;
import ro.unibuc.carrental.exception.ResourceNotFoundException;
import ro.unibuc.carrental.model.Rental;
import ro.unibuc.carrental.model.Review;
import ro.unibuc.carrental.repository.ReviewRepository;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final RentalService rentalService;
    private final PaymentService paymentService;
    private final FleetService fleetService;
    private final Clock clock;

    public ReviewService(ReviewRepository reviewRepository, RentalService rentalService,
                         PaymentService paymentService, FleetService fleetService, Clock clock) {
        this.reviewRepository = reviewRepository;
        this.rentalService = rentalService;
        this.paymentService = paymentService;
        this.fleetService = fleetService;
        this.clock = clock;
    }

    // BR-10
    @Transactional
    public ReviewResponse addReview(Long rentalId, ReviewRequest request) {
        Rental rental = rentalService.findRentalById(rentalId);
        if (!paymentService.isPaid(rentalId)) {
            throw new BusinessRuleException("Only paid rentals can be reviewed");
        }
        if (reviewRepository.existsByRentalId(rentalId)) {
            throw new DuplicateResourceException("Rental " + rentalId + " already has a review");
        }

        Review review = new Review();
        review.setRental(rental);
        review.setRating(request.rating());
        review.setComment(request.comment());
        review.setReviewDate(LocalDate.now(clock));
        return ReviewResponse.from(reviewRepository.save(review));
    }

    @Transactional(readOnly = true)
    public ReviewResponse getReview(Long rentalId) {
        rentalService.findRentalById(rentalId);
        return reviewRepository.findByRentalId(rentalId)
                .map(ReviewResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("Rental " + rentalId + " has no review"));
    }

    @Transactional(readOnly = true)
    public List<ReviewResponse> getCarReviews(Long carId) {
        fleetService.findCarById(carId);
        return reviewRepository.findByCarId(carId).stream()
                .map(ReviewResponse::from)
                .toList();
    }
}
