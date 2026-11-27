package ro.unibuc.carrental.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ro.unibuc.carrental.model.Rental;
import ro.unibuc.carrental.model.RentalStatus;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

@Repository
public interface RentalRepository extends JpaRepository<Rental, Long> {

    /**
     * JPQL condition: rental {@code r} is RESERVED or ACTIVE and overlaps the period (:startDate, :endDate).
     * Shared with {@link CarRepository#findAvailableCars}.
     */
    String OPEN_RENTAL_IN_PERIOD = "r.status IN (ro.unibuc.carrental.model.RentalStatus.RESERVED, "
            + "ro.unibuc.carrental.model.RentalStatus.ACTIVE) "
            + "AND r.startDate < :endDate AND r.endDate > :startDate";

    long countByCustomerIdAndStatusIn(Long customerId, Collection<RentalStatus> statuses);

    @Query("SELECT COUNT(r) > 0 FROM Rental r WHERE r.car.id = :carId AND " + OPEN_RENTAL_IN_PERIOD)
    boolean existsOverlappingRental(@Param("carId") Long carId,
                                    @Param("startDate") LocalDate startDate,
                                    @Param("endDate") LocalDate endDate);

    // A null status returns all the rentals
    @Query("SELECT r FROM Rental r WHERE :status IS NULL OR r.status = :status ORDER BY r.startDate DESC, r.id DESC")
    List<Rental> findAllByOptionalStatus(@Param("status") RentalStatus status);
}
