package com.teamproject8.backend.filter;

public class MenuFilter {
  private Long restrictionId;
  private Long categoryId;
  private Long allergenId;

  public Long getCategoryId() {
    return categoryId;
  }

  public void setCategoryId(Long categoryId) {
    this.categoryId = categoryId;
  }

  public Long getAllergenId() {
    return allergenId;
  }

  public void setAllergenId(Long allergenId) {
    this.allergenId = allergenId;
  }

  public Long getRestrictionId() {
    return restrictionId;
  }

  public void setRestrictionId(Long restrictionId) {
    this.restrictionId = restrictionId;
  }

}
