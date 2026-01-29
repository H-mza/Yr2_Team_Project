package com.teamproject8.backend.models;

/**
 * Represents an allergen that a menu item may have.
 */
public class Allergen {

  private long id;
  private String name;

  /**
   * Construct an Allergen with null attributes.
   */
  public Allergen() {
  }

  /**
   * Construct an Allergen with given attributes.
   *
   * @param id   ID of allergen
   * @param name name of allergen
   */
  public Allergen(long id, String name) {
    this.id = id;
    this.name = name;
  }

  public long getId() {
    return id;
  }

  public String getName() {
    return name;
  }

  public void setId(long id) {
    this.id = id;
  }

  public void setName(String name) {
    this.name = name;
  }
}
