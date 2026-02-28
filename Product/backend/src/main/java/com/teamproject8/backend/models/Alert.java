package com.teamproject8.backend.models;

import com.teamproject8.backend.models.enums.AlertStatus;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class Alert {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private Integer tableNumber;

  @Enumerated(EnumType.STRING)
  private AlertStatus status;

  private LocalDateTime createdAt;

  private LocalDateTime resolvedAt;

  @Column(length = 200)
  private String description;

  public Alert() {}

  public Long getId() {
    return id;
  }

  public Integer getTableNumber() {
    return tableNumber;
  }

  public void setTableNumber(Integer tableNumber) {
    this.tableNumber = tableNumber;
  }

  public AlertStatus getStatus() {
    return status;
  }

  public void setStatus(AlertStatus status) {
    this.status = status;
  }

  public LocalDateTime getCreatedAt() {
    return createdAt;
  }

  public void setCreatedAt(LocalDateTime createdAt) {
    this.createdAt = createdAt;
  }

  public LocalDateTime getResolvedAt() {
    return resolvedAt;
  }

  public void setResolvedAt(LocalDateTime resolvedAt) {
    this.resolvedAt = resolvedAt;
  }

  public String getDescription() {
    return description;
  }

  public void setDescription(String description) {
    this.description = description;
  }
}