package ro.unibuc.carrental.dto;

import ro.unibuc.carrental.model.Payment;
import ro.unibuc.carrental.model.PaymentMethod;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PaymentResponse(Long id, Long rentalId, BigDecimal amount, PaymentMethod method,
                              LocalDate paymentDate) {

    public static PaymentResponse from(Payment payment) {
        return new PaymentResponse(payment.getId(), payment.getRental().getId(), payment.getAmount(),
                payment.getMethod(), payment.getPaymentDate());
    }
}
