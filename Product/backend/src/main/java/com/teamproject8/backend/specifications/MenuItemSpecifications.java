package com.teamproject8.backend.specifications;

import java.util.List;
import org.springframework.data.jpa.domain.Specification;
import com.teamproject8.backend.models.MenuItem;

public class MenuItemSpecifications {

  public static Specification<MenuItem> hasCategory(List<Long> categoryIds) {
    if (categoryIds == null || categoryIds.isEmpty()) {
      return (root, query, cb) -> null;
    }
    return (root, query, cb) -> {
      return root.join("menuCategory").get("id").in(categoryIds);
    };
  }

  public static Specification<MenuItem> hasAllergen(List<Long> allergenIds) {
    if (allergenIds == null || allergenIds.isEmpty()) {
      return (root, query, cb) -> null;
    }
    return (root, query, cb) -> {
      return root.join("allergens").get("id").in(allergenIds);
    };
  }

  public static Specification<MenuItem> hasDietaryRestriction(List<Long> restrictionIds) {
    if (restrictionIds == null || restrictionIds.isEmpty()) {
      return (root, query, cb) -> null;
    }
    return (root, query, cb) -> {
      return root.join("dietaryRestrictions").get("id").in(restrictionIds);
    };
  }
}
