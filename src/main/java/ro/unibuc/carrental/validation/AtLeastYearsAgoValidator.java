package ro.unibuc.carrental.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.time.LocalDate;

public class AtLeastYearsAgoValidator implements ConstraintValidator<AtLeastYearsAgo, LocalDate> {

    private int years;

    @Override
    public void initialize(AtLeastYearsAgo annotation) {
        years = annotation.value();
    }

    @Override
    public boolean isValid(LocalDate date, ConstraintValidatorContext context) {
        // null values are checked by @NotNull
        return date == null || !date.isAfter(LocalDate.now().minusYears(years));
    }
}
