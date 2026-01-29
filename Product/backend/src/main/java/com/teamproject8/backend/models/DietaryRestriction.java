package com.teamproject8.backend.models;

/**
 * Represents a dietary restriction that can apply to a menu item.
 */
public class DietaryRestriction {

  private Long id;
  private String name;

  /**
   * Construct a DietaryRestriction with null attributes.
   */
  public DietaryRestriction() {
  }

  /**
   * Construct a DietaryRestriction with given attributes.
   *
   * @param id   ID of dietary restriction
   * @param name name of dietary restriction
   */
  public DietaryRestriction(Long id, String name) {
    this.id = id;
    this.name = name;
  }

  public Long getId() {
    return id;
  }

  public String getName() {
    return name;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public void setName(String name) {
    this.name = name;
  }
}
