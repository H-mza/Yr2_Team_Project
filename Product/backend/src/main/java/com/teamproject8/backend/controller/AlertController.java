package com.teamproject8.backend.controller;

import com.teamproject8.backend.dto.request.AlertRequest;
import com.teamproject8.backend.models.Alert;
import com.teamproject8.backend.service.AlertService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * API endpoint controller for Alert operations.
 */
@RestController
@RequestMapping("/api/alerts")
public class AlertController {

  private final AlertService alertService;

  /**
   * Construct controller with injected dependency.
   *
   * @param alertService AlertService dependency.
   */
  public AlertController(AlertService alertService) {
    this.alertService = alertService;
  }

  /**
   * API endpoint to create a new alert.
   *
   * @param request Alert request containing table number and description.
   * @return Created alert with status 201.
   */
  @PostMapping
  public ResponseEntity<Alert> create(@RequestBody AlertRequest request) {
    Alert created = alertService.createAlert(request.getTableNumber(), request.getDescription());
    return ResponseEntity.status(HttpStatus.CREATED).body(created);
  }

  /**
   * API endpoint to retrieve all open alerts.
   *
   * @return List of alerts with OPEN status.
   */
  @GetMapping("/open")
  public ResponseEntity<List<Alert>> getOpenAlerts() {
    return ResponseEntity.ok(alertService.getOpenAlerts());
  }

  /**
   * API endpoint to resolve an alert by ID.
   *
   * @param id ID of the alert to resolve.
   * @return Updated alert with RESOLVED status.
   */
  @PutMapping("/{id}/resolve")
  public ResponseEntity<Alert> resolveAlert(@PathVariable Long id) {
    try {
      Alert resolved = alertService.resolveAlert(id);
      return ResponseEntity.ok(resolved);
    } catch (RuntimeException e) {
      return ResponseEntity.notFound().build();
    }
  }

  /**
   * API endpoint to notify other waiters for assistance on a table.
   *
   * @param id ID of the alert requesting assistance
   * @return Updated alert with notifyOthers set to true
   */
  @PutMapping("/{id}/notifyOthers")
  public ResponseEntity<Alert> notifyOthers(@PathVariable Long id) {
    try {
      Alert updated = alertService.notifyOthers(id);
      return ResponseEntity.ok(updated);
    } catch (RuntimeException e) {
      return ResponseEntity.notFound().build();
    }
  }
}
