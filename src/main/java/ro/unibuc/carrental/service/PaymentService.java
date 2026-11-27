package ro.unibuc.carrental.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.unibuc.carrental.dto.PaymentRequest;
import ro.unibuc.carrental.dto.PaymentResponse;
import ro.unibuc.carrental.exception.BusinessRuleException;
import ro.unibuc.carrental.exception.DuplicateResourceException;
import ro.unibuc.carrental.exception.ResourceNotFoundException;
import ro.unibuc.carrental.model.Payment;
import ro.unibuc.carrental.model.Rental;
import ro.unibuc.carrental.model.RentalStatus;
import ro.unibuc.carrental.repository.PaymentRepository;

import java.time.Clock;
import java.time.LocalDate;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final RentalService rentalService;
    private final Clock clock;

    public PaymentService(PaymentRepository paymentRepository, RentalService rentalService, Clock clock) {
        this.paymentRepository = paymentRepository;
        this.rentalService = rentalService;
        this.clock = clock;
    }

    // BR-09
    @Transactional
    public PaymentResponse payRental(Long rentalId, PaymentRequest request) {
        Rental rental = rentalService.findRentalById(rentalId);
        if (rental.getStatus() != RentalStatus.COMPLETED) {
            throw new BusinessRuleException("Only COMPLETED rentals can be paid, this rental is "
                    + rental.getStatus());
        }
        if (isPaid(rentalId)) {
            throw new DuplicateResourceException("Rental " + rentalId + " is already paid");
        }
        if (request.amount().compareTo(rental.getTotalPrice()) != 0) {
            throw new BusinessRuleException("The amount must be equal to the total price: "
                    + rental.getTotalPrice());
        }

        Payment payment = new Payment();
        payment.setRental(rental);
        payment.setAmount(request.amount());
        payment.setMethod(request.method());
        payment.setPaymentDate(LocalDate.now(clock));
        return PaymentResponse.from(paymentRepository.save(payment));
    }

    @Transactional(readOnly = true)
    public PaymentResponse getPayment(Long rentalId) {
        rentalService.findRentalById(rentalId);
        return paymentRepository.findByRentalId(rentalId)
                .map(PaymentResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("Rental " + rentalId + " has no payment"));
    }

    public boolean isPaid(Long rentalId) {
        return paymentRepository.existsByRentalId(rentalId);
    }
}
