package com.teamproject8.backend.service;

import com.teamproject8.backend.models.Alert;
import com.teamproject8.backend.repository.AlertRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AlertService {

  private final AlertRepository alertRepository;

  public AlertService(AlertRepository alertRepository) {
    this.alertRepository = alertRepository;
  }

  public Alert createAlert(Integer tableNumber) {
    return null;
  }

  public List<Alert> getOpenAlerts() {
    return List.of();
  }

  public Alert resolveAlert(Long id) {
    return null;
  }
}