package com.teamproject8.backend.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Annotation for name field validation.
 */
@Constraint(validatedBy = NameValidator.class)
@Target({ ElementType.FIELD, ElementType.PARAMETER })
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface ValidName {

  /**
   * Default error message.
   *
   * @return Error message.
   */
  String message() default "Invalid name";

  /**
   * Required by Jakarta validation.
   *
   * @return Array of group classes.
   */
  Class<?>[] groups() default {};

  /**
   * Required by Jakarta validation.
   *
   * @return Array of payload classes.
   */
  Class<? extends Payload>[] payload() default {};
}
