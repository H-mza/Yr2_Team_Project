package com.teamproject8.backend.filter;

public class MenuFilter {
  private Integer categoryId;
  private Integer allergenId;

  public Integer getCategoryId() {
    return categoryId;
  }

  public void setCategoryId(Integer categoryId) {
    this.categoryId = categoryId;
  }

  public Integer getAllergenId() {
    return allergenId;
  }

  public void setAllergenId(Integer allergenId) {
    this.allergenId = allergenId;
  }

  public Integer getRestrictionId() {
    return restrictionId;
  }

  public void setRestrictionId(Integer restrictionId) {
    this.restrictionId = restrictionId;
  }
  private Integer restrictionId;
}
