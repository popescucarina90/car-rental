package ro.unibuc.carrental.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import ro.unibuc.carrental.model.PaymentMethod;

import java.math.BigDecimal;

public record PaymentRequest(
        @NotNull @Positive @Schema(example = "1224.00") BigDecimal amount,
        @NotNull @Schema(example = "CARD") PaymentMethod method) {
}
