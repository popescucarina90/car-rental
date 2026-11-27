package ro.unibuc.carrental.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import ro.unibuc.carrental.validation.ValidPeriod;

import java.time.LocalDate;
import java.util.List;

@ValidPeriod
public record RentalRequest(
        @NotNull @Schema(example = "1") Long customerId,
        @NotNull @Schema(example = "1") Long carId,
        @NotNull @Schema(example = "2") Long returnBranchId,
        @NotNull @FutureOrPresent @Schema(example = "2027-03-01") LocalDate startDate,
        @NotNull @Schema(example = "2027-03-09") LocalDate endDate,
        @Schema(example = "[2]") List<Long> extraIds) {

    public RentalRequest {
        // extras are optional
        extraIds = extraIds == null ? List.of() : extraIds;
    }
}
