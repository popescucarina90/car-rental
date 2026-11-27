package ro.unibuc.carrental.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import ro.unibuc.carrental.dto.RentalRequest;

import java.time.temporal.ChronoUnit;

public class ValidPeriodValidator implements ConstraintValidator<ValidPeriod, RentalRequest> {

    public static final int MAX_DAYS = 30;

    @Override
    public boolean isValid(RentalRequest request, ConstraintValidatorContext context) {
        // missing dates are reported by @NotNull
        if (request.startDate() == null || request.endDate() == null) {
            return true;
        }
        long days = ChronoUnit.DAYS.between(request.startDate(), request.endDate());
        return days >= 1 && days <= MAX_DAYS;
    }
}
