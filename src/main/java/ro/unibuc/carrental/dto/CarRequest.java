package ro.unibuc.carrental.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import ro.unibuc.carrental.model.Car;
import ro.unibuc.carrental.model.CarCategory;

import java.math.BigDecimal;

public record CarRequest(
        @NotBlank @Pattern(regexp = "^[A-Z]{1,2} \\d{2,3} [A-Z]{3}$",
                message = "must be a Romanian plate number, e.g. B 123 ABC")
        @Schema(example = "TM 55 NEW") String plateNumber,
        @NotBlank @Size(max = 50) @Schema(example = "Ford") String brand,
        @NotBlank @Size(max = 50) @Schema(example = "Focus") String model,
        @NotNull @Schema(example = "COMPACT") CarCategory category,
        @NotNull @Positive @Schema(example = "180.00") BigDecimal dailyRate,
        @NotNull @PositiveOrZero @Schema(example = "1000") Integer mileage,
        @NotNull @Schema(example = "1") Long branchId) {

    public Car toEntity() {
        Car car = new Car();
        car.setPlateNumber(plateNumber);
        car.setBrand(brand);
        car.setModel(model);
        car.setCategory(category);
        car.setDailyRate(dailyRate);
        car.setMileage(mileage);
        return car;
    }
}
