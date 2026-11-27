package ro.unibuc.carrental.dto;

import ro.unibuc.carrental.model.Car;
import ro.unibuc.carrental.model.CarCategory;
import ro.unibuc.carrental.model.CarStatus;

import java.math.BigDecimal;

public record CarResponse(Long id, String plateNumber, String brand, String model, CarCategory category,
                          BigDecimal dailyRate, Integer mileage, CarStatus status, BranchResponse branch) {

    public static CarResponse from(Car car) {
        return new CarResponse(car.getId(), car.getPlateNumber(), car.getBrand(), car.getModel(),
                car.getCategory(), car.getDailyRate(), car.getMileage(), car.getStatus(),
                BranchResponse.from(car.getBranch()));
    }
}
