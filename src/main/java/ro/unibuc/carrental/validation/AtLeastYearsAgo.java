package ro.unibuc.carrental.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * The annotated date must be at least {@code value} years in the past.
 */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = AtLeastYearsAgoValidator.class)
public @interface AtLeastYearsAgo {

    int value();

    String message() default "must be at least {value} years in the past";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
