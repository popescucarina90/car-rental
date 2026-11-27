package ro.unibuc.carrental.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ro.unibuc.carrental.TestData;
import ro.unibuc.carrental.dto.PaymentRequest;
import ro.unibuc.carrental.dto.PaymentResponse;
import ro.unibuc.carrental.exception.BusinessRuleException;
import ro.unibuc.carrental.exception.DuplicateResourceException;
import ro.unibuc.carrental.exception.ResourceNotFoundException;
import ro.unibuc.carrental.model.CarStatus;
import ro.unibuc.carrental.model.Payment;
import ro.unibuc.carrental.model.PaymentMethod;
import ro.unibuc.carrental.model.Rental;
import ro.unibuc.carrental.model.RentalStatus;
import ro.unibuc.carrental.repository.PaymentRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static ro.unibuc.carrental.TestData.TODAY;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    private PaymentService paymentService;

    @Mock
    private PaymentRepository paymentRepository;
    @Mock
    private RentalService rentalService;

    private Rental rental;
    private final PaymentRequest request = new PaymentRequest(new BigDecimal("1000.00"), PaymentMethod.CARD);

    @BeforeEach
    void setUp() {
        paymentService = new PaymentService(paymentRepository, rentalService, TestData.FIXED_CLOCK);
        rental = TestData.rental(1L, TestData.customer(1L, LocalDate.of(2030, 1, 1)),
                TestData.car(1L, TestData.branch(1L), "150.00", CarStatus.AVAILABLE),
                RentalStatus.COMPLETED, TODAY.minusDays(5), TODAY.minusDays(1));
    }

    @Test
    @DisplayName("Pay rental - happy flow")
    void payRentalHappyFlow() {
        // arrange
        when(rentalService.findRentalById(1L)).thenReturn(rental);
        when(paymentRepository.existsByRentalId(1L)).thenReturn(false);
        when(paymentRepository.save(any(Payment.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // act
        PaymentResponse result = paymentService.payRental(1L, request);

        // assert
        assertEquals(new BigDecimal("1000.00"), result.amount());
        assertEquals(PaymentMethod.CARD, result.method());
        assertEquals(TODAY, result.paymentDate());
    }

    @Test
    @DisplayName("Pay rental - rental is not COMPLETED")
    void payRentalNotCompleted() {
        // arrange
        rental.setStatus(RentalStatus.ACTIVE);
        when(rentalService.findRentalById(1L)).thenReturn(rental);

        // act
        BusinessRuleException exception = assertThrows(BusinessRuleException.class,
                () -> paymentService.payRental(1L, request));

        // assert
        assertEquals("Only COMPLETED rentals can be paid, this rental is ACTIVE", exception.getMessage());
        verify(paymentRepository, never()).save(any());
    }

    @Test
    @DisplayName("Pay rental - already paid")
    void payRentalAlreadyPaid() {
        // arrange
        when(rentalService.findRentalById(1L)).thenReturn(rental);
        when(paymentRepository.existsByRentalId(1L)).thenReturn(true);

        // act
        DuplicateResourceException exception = assertThrows(DuplicateResourceException.class,
                () -> paymentService.payRental(1L, request));

        // assert
        assertEquals("Rental 1 is already paid", exception.getMessage());
    }

    @Test
    @DisplayName("Pay rental - amount different from the total price")
    void payRentalWrongAmount() {
        // arrange
        when(rentalService.findRentalById(1L)).thenReturn(rental);
        when(paymentRepository.existsByRentalId(1L)).thenReturn(false);

        // act
        BusinessRuleException exception = assertThrows(BusinessRuleException.class,
                () -> paymentService.payRental(1L, new PaymentRequest(new BigDecimal("999"), PaymentMethod.CASH)));

        // assert
        assertEquals("The amount must be equal to the total price: 1000.00", exception.getMessage());
    }

    @Test
    @DisplayName("Get payment - happy flow")
    void getPaymentHappyFlow() {
        // arrange
        Payment payment = new Payment();
        payment.setRental(rental);
        payment.setAmount(new BigDecimal("1000.00"));
        payment.setMethod(PaymentMethod.CASH);
        payment.setPaymentDate(TODAY);
        when(rentalService.findRentalById(1L)).thenReturn(rental);
        when(paymentRepository.findByRentalId(1L)).thenReturn(Optional.of(payment));

        // act
        PaymentResponse result = paymentService.getPayment(1L);

        // assert
        assertEquals(1L, result.rentalId());
        assertEquals(PaymentMethod.CASH, result.method());
    }

    @Test
    @DisplayName("Get payment - rental has no payment")
    void getPaymentNotFound() {
        // arrange
        when(rentalService.findRentalById(1L)).thenReturn(rental);
        when(paymentRepository.findByRentalId(1L)).thenReturn(Optional.empty());

        // act
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
                () -> paymentService.getPayment(1L));

        // assert
        assertEquals("Rental 1 has no payment", exception.getMessage());
    }
}
