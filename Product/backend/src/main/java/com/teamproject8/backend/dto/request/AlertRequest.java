package com.teamproject8.backend.dto.request;

/**
 * Request object used when creating a new alert.
 */
public class AlertRequest {

  private Integer tableNumber;
  private String description;

  public Integer getTableNumber() {
    return tableNumber;
  }

  public void setTableNumber(Integer tableNumber) {
    this.tableNumber = tableNumber;
  }

  public String getDescription() {
    return description;
  }

  public void setDescription(String description) {
    this.description = description;
  }
}
