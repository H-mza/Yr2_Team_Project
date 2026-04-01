package com.teamproject8.backend.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.teamproject8.backend.dto.CustomerDto;
import com.teamproject8.backend.dto.OrderDto;
import com.teamproject8.backend.dto.OrderMenuItemDto;
import com.teamproject8.backend.dto.StaffDto;
import com.teamproject8.backend.dto.events.OrderCreatedEvent;
import com.teamproject8.backend.factory.UserFactory;
import com.teamproject8.backend.mapper.OrderMapper;
import com.teamproject8.backend.models.AdminStaff;
import com.teamproject8.backend.models.Customer;
import com.teamproject8.backend.models.KitchenStaff;
import com.teamproject8.backend.models.WaiterStaff;
import com.teamproject8.backend.sse.SseChannel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import com.teamproject8.backend.models.Order;
import com.teamproject8.backend.models.enums.OrderStatus;
import com.teamproject8.backend.repository.OrderRepository;
import com.teamproject8.backend.repository.WaiterStaffRepository;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;

public class OrderServiceTest {

  @Mock
  private OrderRepository orderRepository;
  @Mock
  private WaiterStaffRepository waiterStaffRepository;
  @Mock
  private NotificationService notificationService;
  @Mock
  private OrderMapper orderMapper;

  @Mock
  private SseChannel<Customer> customerChannel;
  @Mock
  private SseChannel<WaiterStaff> waiterChannel;
  @Mock
  private SseChannel<KitchenStaff> kitchenChannel;
  @Mock
  private SseChannel<AdminStaff> adminChannel;

  private UserFactory userFactory = new UserFactory();

  @InjectMocks
  private OrderService orderService;

  private Order order;

  @BeforeEach
  void setup() {
    MockitoAnnotations.openMocks(this);

    order = new Order();
    order.setId(1L);
    order.setTableNumber(5L);
    order.setStatus(OrderStatus.PREPARING); // initial state doesn't matter
    order.setCustomer(userFactory.customer(
        1L,
        "Name",
        "email@example.com",
        "Password123"
    ));

    when(orderRepository.save(any(Order.class))).thenReturn(order);

    when(orderMapper.toDto(any(Order.class)))
        .thenReturn(new OrderDto(
            order.getId(),
            order.getCreationTime(),
            order.getTableNumber(),
            order.getStatus(),
            null,
            null,
            null
        ));

    when(notificationService.getCustomerChannel()).thenReturn(customerChannel);
    when(notificationService.getWaiterChannel()).thenReturn(waiterChannel);
    when(notificationService.getKitchenChannel()).thenReturn(kitchenChannel);
    when(notificationService.getAdminChannel()).thenReturn(adminChannel);
  }

  @Test
  void notifiesOnOrdered() {
    // notification triggered when status becomes ORDERED

    when(orderRepository.save(any(Order.class))).thenReturn(order);

    orderService.updateOrderStatus(order, OrderStatus.ORDERED);

    verify(notificationService).getCustomerChannel();
    verify(notificationService).getWaiterChannel();
    verify(notificationService).getKitchenChannel();
    verify(notificationService).getAdminChannel();
    verify(adminChannel).notifyAll(eq("order-created"), any());
  }

  @Test
  void sendsCorrectData() {
    // notification contains correct order data

    orderService.updateOrderStatus(order, OrderStatus.ORDERED);

    verify(customerChannel).notify(eq(order.getCustomer()), eq("order-created"), argThat(
        event -> {
          if (!(event instanceof OrderCreatedEvent orderCreatedEvent)) {
            return false;
          }
          return orderCreatedEvent.orderDto().id().equals(order.getId()) &&
              orderCreatedEvent.orderDto().tableNumber().equals(order.getTableNumber());
        }
    ));
  }

  @Test
  void assignWaiterSuccess() {
    WaiterStaff waiter = userFactory.waiter(2L, "Waiter", "waiter@test.com", "pass", true);
    when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
    when(waiterStaffRepository.findById(2L)).thenReturn(Optional.of(waiter));
    when(orderRepository.save(any(Order.class))).thenReturn(order);

    Order result = orderService.assignWaiter(1L, 2L);

    assertEquals(waiter, result.getWaiter());
    verify(orderRepository).save(order);
  }

  @Test
  void assignWaiterOrderNotFound() {
    when(orderRepository.findById(999L)).thenReturn(Optional.empty());

    assertThrows(IllegalArgumentException.class, () -> orderService.assignWaiter(999L, 1L));
  }

  @Test
  void assignWaiterWaiterNotFound() {
    when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
    when(waiterStaffRepository.findById(999L)).thenReturn(Optional.empty());

    assertThrows(IllegalArgumentException.class, () -> orderService.assignWaiter(1L, 999L));
  }
}
