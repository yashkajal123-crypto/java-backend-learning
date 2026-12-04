package com.codingshuffle.SpringbootwebTutorial.module2_RestAPIs.annotations;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.FIELD , ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(
        validatedBy = {EmployeeRoleValidator.class}
)
public @interface EmployeeRoleValidation {

    // boilerplate code used to create a custom annotation taken just from any standard validation annotation like the @min
    String message() default "Role of the Employee should either be ADMIN or USER";

    Class<?>[] groups() default { };

    Class<? extends Payload>[] payload() default { };

}
