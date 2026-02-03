package com.teamproject8.backend.specifications;

import org.springframework.data.jpa.domain.Specification;
import com.teamproject8.backend.models.MenuItem;

public class MenuItemSpecifications {

  public static Specification<MenuItem> hasCategory(Long categoryId) {
    if (categoryId == null) {
      return null;
    }
    return (root, query, cb) -> {
      return cb.equal(root.get("menuCategory").get("id"), categoryId);
    };
  }

  public static Specification<MenuItem> hasAllergen(Long allergenId) {
    if (allergenId == null) {
      return null;
    }
    return (root, query, cb) -> {
      return cb.equal(root.join("allergens").get("id"), allergenId);
    };
  }

  public static Specification<MenuItem> hasDietaryRestriction(Long restrictionId) {
    if (restrictionId == null) {
      return null;
    }
    return (root, query, cb) -> {
      return cb.equal(root.join("dietaryRestrictions").get("id"), restrictionId);
    };
  }
}
