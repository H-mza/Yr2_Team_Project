package com.teamproject8.backend.service;

import com.teamproject8.backend.models.Alert;
import com.teamproject8.backend.models.enums.AlertStatus;
import com.teamproject8.backend.repository.AlertRepository;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class AlertService {

  private final AlertRepository alertRepository;

  public AlertService(AlertRepository alertRepository) {
    this.alertRepository = alertRepository;
  }

  public Alert createAlert(Integer tableNumber, String description) {
    Alert alert = new Alert();
    alert.setTableNumber(tableNumber);
    alert.setStatus(AlertStatus.OPEN);
    alert.setCreatedAt(LocalDateTime.now());
    alert.setDescription(description);
    return alertRepository.save(alert);
  }

  public List<Alert> getOpenAlerts() {
    return alertRepository.findByStatus(AlertStatus.OPEN);
  }

  public Alert resolveAlert(Long id) {
    Optional<Alert> optionalAlert = alertRepository.findById(id);

    if (optionalAlert.isEmpty()) {
      throw new RuntimeException("Alert not found");
    }

    Alert alert = optionalAlert.get();

    alert.setStatus(AlertStatus.RESOLVED);
    alert.setResolvedAt(LocalDateTime.now());

    return alertRepository.save(alert);
  }
}