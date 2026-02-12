package com.teamproject8.backend.specifications;

import com.teamproject8.backend.models.MenuItem;
import java.util.List;
import org.springframework.data.jpa.domain.Specification;


/**
 * This is the specification class for MenuItem. It constructs rules for what to retrieve from the
 * database based on filters.
 */
public class MenuItemSpecifications {

  /**
   * This is the method which generates a specification to retrieve items from the database based on
   * category.
   *
   * @param categoryIds This is a list containing the ids of all categories that should be included
   *        in the filter.
   * @return This returns a specification filtering the required categories.
   */
  public static Specification<MenuItem> hasCategory(List<Long> categoryIds) {
    if (categoryIds == null || categoryIds.isEmpty()) {
      return (root, query, cb) -> null;
    }
    return (root, query, cb) -> {
      return root.join("menuCategory").get("id").in(categoryIds);
    };
  }

  /**
   * This is the method which generates a specification to retrieve items from the database based on
   * allergen.
   *
   * @param allergenIds This is a list containing the ids of all allergens that should be included
   *        in the filter.
   * @return This returns a specification filtering the required allergens.
   */
  public static Specification<MenuItem> hasAllergen(List<Long> allergenIds) {
    if (allergenIds == null || allergenIds.isEmpty()) {
      return (root, query, cb) -> null;
    }
    return (root, query, cb) -> {
      return root.join("allergens").get("id").in(allergenIds);
    };
  }

  /**
   * This is the method which generates a specification to retrieve items from the database based on
   * dietary restrictions.
   *
   * @param restrictionIds allergenIds This is a list containing the ids of all dietary restrictions
   *        that should be included in the filter.
   * @return This returns a specification filtering the required dietary restrictions.
   */
  public static Specification<MenuItem> hasDietaryRestriction(List<Long> restrictionIds) {
    if (restrictionIds == null || restrictionIds.isEmpty()) {
      return (root, query, cb) -> null;
    }
    return (root, query, cb) -> {
      return root.join("dietaryRestrictions").get("id").in(restrictionIds);
    };
  }
}
