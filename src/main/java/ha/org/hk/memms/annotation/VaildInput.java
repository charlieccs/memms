package ha.org.hk.memms.annotation;

import ha.org.hk.memms.utils.InputValidator;

import javax.validation.Constraint;
import javax.validation.Payload;
import javax.validation.Valid;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = InputValidator.class)
public @interface VaildInput {
    String message() default "Input format is invalid";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
