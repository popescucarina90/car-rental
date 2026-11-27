package ro.unibuc.carrental.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ro.unibuc.carrental.model.Review;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {

    boolean existsByRentalId(Long rentalId);

    Optional<Review> findByRentalId(Long rentalId);

    @Query(value = """
            SELECT rv.* FROM reviews rv
            JOIN rentals r ON r.id = rv.rental_id
            WHERE r.car_id = :carId
            ORDER BY rv.review_date DESC
            """, nativeQuery = true)
    List<Review> findByCarId(@Param("carId") Long carId);
}
