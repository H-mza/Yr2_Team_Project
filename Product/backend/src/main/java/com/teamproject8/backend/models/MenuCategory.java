package com.teamproject8.backend.models;

/**
 * Represents a category of menu items.
 */
public class MenuCategory {

  private Long id;
  private String name;
  private Long displayOrder;

  /**
   * Construct a MenuCategory with null attributes.
   */
  public MenuCategory() {
  }

  /**
   * Construct a MenuCategory with given attributes.
   *
   * @param id           ID of category
   * @param name         name of category
   * @param displayOrder display order of category
   */
  public MenuCategory(Long id, String name, Long displayOrder) {
    this.id = id;
    this.name = name;
    this.displayOrder = displayOrder;
  }

  public Long getId() {
    return id;
  }

  public String getName() {
    return name;
  }

  public Long getDisplayOrder() {
    return displayOrder;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public void setName(String name) {
    this.name = name;
  }

  public void setDisplayOrder(Long displayOrder) {
    this.displayOrder = displayOrder;
  }
}
