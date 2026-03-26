package com.teamproject8.backend.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.util.regex.Pattern;

/**
 * Validator for Email field.
 */
public class EmailValidator implements ConstraintValidator<ValidEmail, String> {

  private static final int MAX_LENGTH = 255;
  private static final Pattern pattern = Pattern.compile(
      "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");

  /**
   * Check if Email field is valid.
   *
   * @param email The email to validate.
   * @param context Contains contextual data for validation.
   * @return True if valid.
   */
  @Override
  public boolean isValid(String email, ConstraintValidatorContext context) {
    if (!pattern.matcher(email).matches()) {
      context.buildConstraintViolationWithTemplate(
          "Email is not valid"
      ).addConstraintViolation();
      return false;
    }
    if (email.length() > MAX_LENGTH) {
      context.buildConstraintViolationWithTemplate(
          "Email must be shorter than " + MAX_LENGTH + " characters"
      ).addConstraintViolation();
      return false;
    }
    return true;
  }
}
