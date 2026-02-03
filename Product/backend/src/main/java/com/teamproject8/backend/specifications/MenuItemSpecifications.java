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
    // TODO Auto-generated method stub
    return null;
  }

  public static Specification<MenuItem> hasRestriction(Long restrictionId) {
    // TODO Auto-generated method stub
    return null;
  }
}
