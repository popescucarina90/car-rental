package ro.unibuc.carrental.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * The rental must end after it starts and last at most {@link ValidPeriodValidator#MAX_DAYS} days.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = ValidPeriodValidator.class)
public @interface ValidPeriod {

    String message() default "endDate must be after startDate and a rental can last at most 30 days";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
