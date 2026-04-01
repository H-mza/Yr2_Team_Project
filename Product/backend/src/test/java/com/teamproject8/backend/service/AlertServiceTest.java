package com.teamproject8.backend.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.teamproject8.backend.models.AdminStaff;
import com.teamproject8.backend.models.Alert;
import com.teamproject8.backend.models.enums.AlertStatus;
import com.teamproject8.backend.repository.AlertRepository;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import com.teamproject8.backend.sse.SseChannel;

@ExtendWith(MockitoExtension.class)
@Transactional
@ActiveProfiles("test")
class AlertServiceTest {

  @Mock
  private AlertRepository alertRepository;

  @Mock
  private NotificationService notificationService;

  @Mock
  private SseChannel<AdminStaff> adminChannel;

  @InjectMocks
  private AlertService alertService;

  @BeforeEach
  void setup() {
    lenient().when(notificationService.getAdminChannel()).thenReturn(adminChannel);
  }

  // checks createAlert saves an alert with the right table number
  @Test
  void createAlert_setsTableNumber() {
    when(alertRepository.save(any(Alert.class))).thenAnswer(inv -> inv.getArgument(0));

    Alert created = alertService.createAlert(5, null);

    assertEquals(5, created.getTableNumber());
    verify(alertRepository).save(any(Alert.class));
    verify(adminChannel).notifyAll(any());
  }

  // checks createAlert sets status to OPEN
  @Test
  void createAlert_setsStatusOpen() {
    when(alertRepository.save(any(Alert.class))).thenAnswer(inv -> inv.getArgument(0));

    Alert created = alertService.createAlert(7, null);

    assertEquals(AlertStatus.OPEN, created.getStatus());
    verify(alertRepository).save(any(Alert.class));
  }

  // checks getOpenAlerts returns an empty list if repo returns empty
  @Test
  void getOpenAlerts_returnsEmptyList() {
    when(alertRepository.findByStatus(AlertStatus.OPEN)).thenReturn(List.of());

    List<Alert> result = alertService.getOpenAlerts();

    assertTrue(result.isEmpty());
  }

  // checks getOpenAlerts returns the same alerts from repo
  @Test
  void getOpenAlerts_returnsOpenAlertsFromRepo() {
    Alert openAlertOne = new Alert();
    openAlertOne.setStatus(AlertStatus.OPEN);

    Alert openAlertTwo = new Alert();
    openAlertTwo.setStatus(AlertStatus.OPEN);

    when(alertRepository.findByStatus(AlertStatus.OPEN))
        .thenReturn(List.of(openAlertOne, openAlertTwo));

    List<Alert> result = alertService.getOpenAlerts();

    assertEquals(2, result.size());
    assertSame(openAlertOne, result.get(0));
    assertSame(openAlertTwo, result.get(1));
  }

  // checks createAlert leaves resolvedAt null
  @Test
  void createAlert_resolvedAtIsNull() {
    when(alertRepository.save(any(Alert.class))).thenAnswer(inv -> inv.getArgument(0));

    Alert created = alertService.createAlert(3, null);

    assertNull(created.getResolvedAt());
  }

  // checks resolveAlert changes status from OPEN to RESOLVED
  @Test
  void resolveAlert_setsStatusToResolved() {
    Alert existingAlert = new Alert();
    existingAlert.setStatus(AlertStatus.OPEN);

    when(alertRepository.findById(1L)).thenReturn(Optional.of(existingAlert));
    when(alertRepository.save(existingAlert)).thenReturn(existingAlert);

    Alert result = alertService.resolveAlert(1L);

    assertEquals(AlertStatus.RESOLVED, result.getStatus());
    verify(adminChannel).notifyAll(any());
  }

  // checks resolveAlert sets the resolvedAt timestamp
  @Test
  void resolveAlert_setsResolvedAtTimestamp() {
    Alert existingAlert = new Alert();
    existingAlert.setStatus(AlertStatus.OPEN);

    when(alertRepository.findById(1L)).thenReturn(Optional.of(existingAlert));
    when(alertRepository.save(existingAlert)).thenReturn(existingAlert);

    Alert result = alertService.resolveAlert(1L);

    assertNotNull(result.getResolvedAt());
  }

  // checks resolveAlert throws exception when id not found
  @Test
  void resolveAlert_throwsException_whenIdNotFound() {
    when(alertRepository.findById(99L)).thenReturn(Optional.empty());

    assertThrows(RuntimeException.class, () -> alertService.resolveAlert(99L));
  }

  // checks createAlert sets description correctly
  @Test
  void createAlert_setsDescription() {
    when(alertRepository.save(any(Alert.class))).thenAnswer(inv -> inv.getArgument(0));

    Alert created = alertService.createAlert(5, "Need water");

    assertEquals("Need water", created.getDescription());
  }

  // Sets notifyOthers flag
  @Test
  void notifyOthers_setsFlag() {
    Alert alert = new Alert();
    alert.setNotifyOthers(false);

    when(alertRepository.findById(1L)).thenReturn(Optional.of(alert));
    when(alertRepository.save(alert)).thenReturn(alert);

    Alert result = alertService.notifyOthers(1L);

    assertTrue(result.getNotifyOthers());
  }

  // Saves updated alert
  @Test
  void notifyOthers_savesAlert() {
    Alert alert = new Alert();

    when(alertRepository.findById(1L)).thenReturn(Optional.of(alert));
    when(alertRepository.save(alert)).thenReturn(alert);

    alertService.notifyOthers(1L);

    verify(alertRepository).save(alert);
  }

  // Throws if alert missing
  @Test
  void notifyOthers_alertNotFound() {
    when(alertRepository.findById(1L)).thenReturn(Optional.empty());

    assertThrows(RuntimeException.class, () -> alertService.notifyOthers(1L));
  }
}
