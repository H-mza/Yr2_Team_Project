package com.teamproject8.backend.repository;

import com.teamproject8.backend.models.Alert;
import com.teamproject8.backend.models.enums.AlertStatus;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository interface for Alert persistence operations.
 */
public interface AlertRepository extends JpaRepository<Alert, Long> {

  /**
   * Retrieve alerts by status.
   *
   * @param status Alert status to filter by.
   * @return List of alerts matching the given status.
   */
  List<Alert> findByStatus(AlertStatus status);

  List<Alert> findByTableNumber(Integer tableNumber);
}