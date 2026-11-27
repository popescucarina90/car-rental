package ro.unibuc.carrental.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record ReturnRequest(@NotNull @PositiveOrZero @Schema(example = "46000") Integer mileage) {
}
