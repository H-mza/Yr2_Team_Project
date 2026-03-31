package com.teamproject8.backend.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * Validator for Name field.
 */
public class NameValidator implements ConstraintValidator<ValidName, String> {

  private static final int MIN_LENGTH = 2;
  private static final int MAX_LENGTH = 100;

  /**
   * Check if Name field is valid.
   *
   * @param name The name to validate.
   * @param context Contains contextual data for validation.
   * @return True if valid.
   */
  @Override
  public boolean isValid(String name, ConstraintValidatorContext context) {
    if (name.length() < MIN_LENGTH || name.length() > MAX_LENGTH) {
      context.buildConstraintViolationWithTemplate(
          "Name must be " + MIN_LENGTH + " - " + MAX_LENGTH + " characters long"
      ).addConstraintViolation();
      return false;
    }
    return true;
  }
}
