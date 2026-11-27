package ro.unibuc.carrental.dto;

import ro.unibuc.carrental.model.Review;

import java.time.LocalDate;

public record ReviewResponse(Long id, Long rentalId, String customerName, Integer rating, String comment,
                             LocalDate reviewDate) {

    public static ReviewResponse from(Review review) {
        return new ReviewResponse(review.getId(), review.getRental().getId(),
                review.getRental().getCustomer().getFullName(), review.getRating(), review.getComment(),
                review.getReviewDate());
    }
}
