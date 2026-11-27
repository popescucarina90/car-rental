package ro.unibuc.carrental.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ro.unibuc.carrental.model.Payment;

import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {

    boolean existsByRentalId(Long rentalId);

    Optional<Payment> findByRentalId(Long rentalId);
}
