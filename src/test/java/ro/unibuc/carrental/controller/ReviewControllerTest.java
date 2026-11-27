package ro.unibuc.carrental.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import ro.unibuc.carrental.dto.ReviewRequest;
import ro.unibuc.carrental.dto.ReviewResponse;
import ro.unibuc.carrental.exception.ResourceNotFoundException;
import ro.unibuc.carrental.service.ReviewService;

import java.time.LocalDate;
import java.util.List;

import static org.hamcrest.Matchers.endsWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ReviewController.class)
class ReviewControllerTest extends AbstractControllerTest {

    @MockitoBean
    private ReviewService reviewService;

    private final ReviewResponse response = new ReviewResponse(2L, 3L, "Maria Ionescu", 4, "Good SUV",
            LocalDate.of(2026, 11, 11));

    @Test
    @DisplayName("POST /api/rentals/{id}/review - created")
    void addReview() throws Exception {
        when(reviewService.addReview(eq(3L), any(ReviewRequest.class))).thenReturn(response);

        postJson("/api/rentals/3/review", new ReviewRequest(4, "Good SUV"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith("/api/rentals/3/review")))
                .andExpect(jsonPath("$.rating").value(4));
    }

    @Test
    @DisplayName("POST /api/rentals/{id}/review - rating out of range")
    void addReviewInvalidRating() throws Exception {
        postJson("/api/rentals/3/review", new ReviewRequest(6, null))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("rating: must be less than or equal to 5"));
    }

    @Test
    @DisplayName("GET /api/rentals/{id}/review")
    void getReview() throws Exception {
        when(reviewService.getReview(3L)).thenReturn(response);

        mockMvc.perform(get("/api/rentals/3/review"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.comment").value("Good SUV"));
    }

    @Test
    @DisplayName("GET /api/rentals/{id}/review - no review")
    void getReviewNotFound() throws Exception {
        when(reviewService.getReview(2L)).thenThrow(new ResourceNotFoundException("Rental 2 has no review"));

        mockMvc.perform(get("/api/rentals/2/review"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Rental 2 has no review"));
    }

    @Test
    @DisplayName("GET /api/cars/{id}/reviews")
    void getCarReviews() throws Exception {
        when(reviewService.getCarReviews(3L)).thenReturn(List.of(response));

        mockMvc.perform(get("/api/cars/3/reviews"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].customerName").value("Maria Ionescu"));
    }
}
