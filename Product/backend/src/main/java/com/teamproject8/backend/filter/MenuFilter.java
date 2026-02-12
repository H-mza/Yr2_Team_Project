package com.teamproject8.backend.filter;

import java.util.List;

/**
 * This class acts as a datastore for which filters should be used when searching the database.
 */
public class MenuFilter {
  private List<Long> restrictionIds;
  private List<Long> categoryIds;
  private List<Long> allergenIds;

  public List<Long> getCategoryIds() {
    return categoryIds;
  }

  public void setCategoryIds(List<Long> categoryId) {
    this.categoryIds = categoryId;
  }

  public List<Long> getAllergenIds() {
    return allergenIds;
  }

  public void setAllergenIds(List<Long> allergenId) {
    this.allergenIds = allergenId;
  }

  public List<Long> getRestrictionIds() {
    return restrictionIds;
  }

  public void setRestrictionIds(List<Long> restrictionId) {
    this.restrictionIds = restrictionId;
  }

}
