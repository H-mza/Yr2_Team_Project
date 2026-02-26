package com.teamproject8.backend.repository;

import com.teamproject8.backend.models.Alert;
import com.teamproject8.backend.models.enums.AlertStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AlertRepository extends JpaRepository<Alert, Long> {

  List<Alert> findByStatus(AlertStatus status);
}