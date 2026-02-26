package com.teamproject8.backend.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.teamproject8.backend.models.Alert;
import com.teamproject8.backend.models.enums.AlertStatus;
import com.teamproject8.backend.repository.AlertRepository;

@ExtendWith(MockitoExtension.class)
class AlertServiceTest {

  @Mock
  private AlertRepository alertRepository;

  @InjectMocks
  private AlertService alertService;

  // checks createAlert saves an alert with the right table number
  @Test
  void createAlert_setsTableNumber() {
    when(alertRepository.save(any(Alert.class))).thenAnswer(inv -> inv.getArgument(0));

    Alert created = alertService.createAlert(5);

    assertEquals(5, created.getTableNumber());
    verify(alertRepository).save(any(Alert.class));
  }

  // checks createAlert sets status to OPEN
  @Test
  void createAlert_setsStatusOpen() {
    when(alertRepository.save(any(Alert.class))).thenAnswer(inv -> inv.getArgument(0));

    Alert created = alertService.createAlert(7);

    assertEquals(AlertStatus.OPEN, created.getStatus());
    verify(alertRepository).save(any(Alert.class));
  }

}
