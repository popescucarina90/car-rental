package ro.unibuc.carrental.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ro.unibuc.carrental.model.Car;
import ro.unibuc.carrental.model.CarCategory;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface CarRepository extends JpaRepository<Car, Long> {

    boolean existsByPlateNumber(String plateNumber);

    // Cars not in maintenance and without a reserved/active rental overlapping the period
    @Query("SELECT c FROM Car c"
            + " WHERE c.status <> ro.unibuc.carrental.model.CarStatus.MAINTENANCE"
            + " AND (:city IS NULL OR LOWER(c.branch.city) = LOWER(:city))"
            + " AND (:category IS NULL OR c.category = :category)"
            + " AND NOT EXISTS (SELECT r FROM Rental r WHERE r.car = c AND "
            + RentalRepository.OPEN_RENTAL_IN_PERIOD + ")"
            + " ORDER BY c.id")
    List<Car> findAvailableCars(@Param("startDate") LocalDate startDate,
                                @Param("endDate") LocalDate endDate,
                                @Param("city") String city,
                                @Param("category") CarCategory category);
}
