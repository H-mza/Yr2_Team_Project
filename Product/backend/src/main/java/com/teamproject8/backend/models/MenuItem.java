package com.teamproject8.backend.models;

/**
 * Represents an item on the restaurant menu.
 */
public class MenuItem {

  private Long id;
  private String name;
  private String description;
  private Long price;
  private Long calories;
  private Long stock;

  /**
   * Construct a MenuItem with null attributes.
   */
  public MenuItem() {

  }

  /**
   * Construct a MenuItem with given attributes.
   *
   * @param id          ID of item
   * @param name        name of item
   * @param description description of item
   * @param price       price of item
   * @param calories    number of calories of item
   * @param stock       amount of item in stock
   */
  public MenuItem(Long id, String name, String description, Long price, Long calories, Long stock) {
    this.id = id;
    this.name = name;
    this.description = description;
    this.price = price;
    this.calories = calories;
    this.stock = stock;
  }

  public Long getId() {
    return id;
  }

  public String getName() {
    return name;
  }

  public String getDescription() {
    return description;
  }

  public Long getPrice() {
    return price;
  }

  public Long getCalories() {
    return calories;
  }

  public Long getStock() {
    return stock;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public void setName(String name) {
    this.name = name;
  }

  public void setDescription(String description) {
    this.description = description;
  }

  public void setPrice(Long price) {
    this.price = price;
  }

  public void setCalories(Long calories) {
    this.calories = calories;
  }

  public void setStock(Long stock) {
    this.stock = stock;
  }
}
