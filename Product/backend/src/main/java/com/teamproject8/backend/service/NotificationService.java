package com.teamproject8.backend.service;

import com.teamproject8.backend.models.AdminStaff;
import com.teamproject8.backend.models.Customer;
import com.teamproject8.backend.models.KitchenStaff;
import com.teamproject8.backend.models.WaiterStaff;
import com.teamproject8.backend.sse.SseChannel;
import org.springframework.stereotype.Service;

/**
 * Manages SSE connections and broadcasts order-ready notifications to waiter clients.
 */
@Service
public class NotificationService {

  private final SseChannel<Customer> customerChannel = new SseChannel<>();
  private final SseChannel<WaiterStaff> waiterChannel = new SseChannel<>();
  private final SseChannel<KitchenStaff> kitchenChannel = new SseChannel<>();
  private final SseChannel<AdminStaff> adminChannel = new SseChannel<>();

  public SseChannel<Customer> getCustomerChannel() {
    return customerChannel;
  }

  public SseChannel<WaiterStaff> getWaiterChannel() {
    return waiterChannel;
  }

  public SseChannel<KitchenStaff> getKitchenChannel() {
    return kitchenChannel;
  }

  public SseChannel<AdminStaff> getAdminChannel() {
    return adminChannel;
  }
}
