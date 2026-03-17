package com.teamproject8.backend.service;

import com.teamproject8.backend.models.Alert;
import com.teamproject8.backend.models.enums.AlertStatus;
import com.teamproject8.backend.repository.AlertRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;

/**
 * Handles the main logic for creating and managing alerts.
 */
@Service
public class AlertService {

  private final AlertRepository alertRepository;

  /**
   * Constructor for AlertService.
   *
   * @param alertRepository repository used to access alert data
   */
  public AlertService(AlertRepository alertRepository) {
    this.alertRepository = alertRepository;
  }

  /**
   * Creates a new alert when a customer presses the call waiter button.
   *
   * @param tableNumber table number that requested help
   * @param description optional message from the customer
   * @return saved alert
   */
  public Alert createAlert(Integer tableNumber, String description) {
    Alert alert = new Alert();
    alert.setTableNumber(tableNumber);
    alert.setStatus(AlertStatus.OPEN);
    alert.setDescription(description);
    return alertRepository.save(alert);
  }

  /**
   * Gets all alerts that are still open.
   *
   * @return list of open alerts
   */
  public List<Alert> getOpenAlerts() {
    return alertRepository.findByStatus(AlertStatus.OPEN);
  }

  /**
   * Resolves an alert by changing its status to RESOLVED.
   *
   * @param id id of the alert
   * @return updated alert
   */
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

  /**
   * Notifies other waiters that assistance is needed for a specific alert.
   *
   * @param id ID of the alert
   * @return Updated alert with notifyOthers flag set to true
   */
  public Alert notifyOthers(Long id) {
    Optional<Alert> optionalAlert = alertRepository.findById(id);

    if (optionalAlert.isEmpty()) {
      throw new RuntimeException("Alert not found");
    }

    Alert alert = optionalAlert.get();
    alert.setNotifyOthers(true);
    return alertRepository.save(alert);
  }
}