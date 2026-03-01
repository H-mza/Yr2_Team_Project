package com.teamproject8.backend.controller;

import com.teamproject8.backend.models.Alert;
import com.teamproject8.backend.service.AlertService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/alerts")
public class AlertController {

  private final AlertService alertService;

  public AlertController(AlertService alertService) {
    this.alertService = alertService;
  }

  @PostMapping
  public ResponseEntity<Alert> create(@RequestBody Alert alert) {
    Alert created = alertService.createAlert(alert.getTableNumber(), alert.getDescription());
    return ResponseEntity.status(HttpStatus.CREATED).body(created);
  }

  @GetMapping("/open")
  public ResponseEntity<List<Alert>> getOpenAlerts() {
    return ResponseEntity.ok(alertService.getOpenAlerts());
  }

  @PutMapping("/{id}/resolve")
  public ResponseEntity<Alert> resolveAlert(@PathVariable Long id) {
    Alert resolved = alertService.resolveAlert(id);
    return ResponseEntity.ok(resolved);
  }
}