package ro.unibuc.carrental.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import ro.unibuc.carrental.model.CarStatus;

public record CarStatusRequest(@NotNull @Schema(example = "MAINTENANCE") CarStatus status) {
}
