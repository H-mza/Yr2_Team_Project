package com.teamproject8.backend.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.util.regex.Pattern;

/**
 * Validator for Password field.
 */
public class PasswordValidator implements ConstraintValidator<ValidPassword, String> {

  private static final int MIN_LENGTH = 8;
  private static final int MAX_LENGTH = 72;
  private static final Pattern pattern = Pattern.compile(
      "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).+$");

  /**
   * Check if Password field is valid.
   *
   * @param password The password to validate.
   * @param context Contains contextual data for validation.
   * @return True if valid.
   */
  @Override
  public boolean isValid(String password, ConstraintValidatorContext context) {
    if (!pattern.matcher(password).matches()) {
      context.buildConstraintViolationWithTemplate(
          "Password must contain lowercase, UPPERCASE, and number (0-9)"
      ).addConstraintViolation();
      return false;
    }
    if (password.length() < MIN_LENGTH || password.length() > MAX_LENGTH) {
      context.buildConstraintViolationWithTemplate(
          "Password must be between " + MIN_LENGTH + " and " + MAX_LENGTH + " characters long"
      ).addConstraintViolation();
      return false;
    }
    return true;
  }
}
