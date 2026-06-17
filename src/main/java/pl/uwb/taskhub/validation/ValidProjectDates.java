package pl.uwb.taskhub.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Documented
@Constraint(validatedBy = ProjectDatesValidator.class)
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidProjectDates {
    String message() default "Termin zakończenia nie może być wcześniejszy niż data rozpoczęcia";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
