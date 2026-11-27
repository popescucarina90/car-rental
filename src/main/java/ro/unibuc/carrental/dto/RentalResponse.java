package ro.unibuc.carrental.dto;

import ro.unibuc.carrental.model.Extra;
import ro.unibuc.carrental.model.Rental;
import ro.unibuc.carrental.model.RentalStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record RentalResponse(Long id, Long customerId, String customerName, Long carId, String carPlateNumber,
                             String pickupBranch, String returnBranch, LocalDate startDate, LocalDate endDate,
                             LocalDate actualReturnDate, List<String> extras, RentalStatus status,
                             BigDecimal totalPrice, BigDecimal lateFee) {

    public static RentalResponse from(Rental rental) {
        return new RentalResponse(rental.getId(),
                rental.getCustomer().getId(),
                rental.getCustomer().getFullName(),
                rental.getCar().getId(),
                rental.getCar().getPlateNumber(),
                rental.getPickupBranch().getName(),
                rental.getReturnBranch().getName(),
                rental.getStartDate(),
                rental.getEndDate(),
                rental.getActualReturnDate(),
                rental.getExtras().stream().map(Extra::getName).toList(),
                rental.getStatus(),
                rental.getTotalPrice(),
                rental.getLateFee());
    }
}
