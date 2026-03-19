package com.teamproject8.backend.service;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import com.teamproject8.backend.models.Order;
import com.teamproject8.backend.models.enums.OrderStatus;
import com.teamproject8.backend.repository.OrderRepository;

public class OrderServiceTest {

  @Mock
  private OrderRepository orderRepository;

  @Mock
  private NotificationService notificationService;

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
  }

//  @Test
//  void notifiesOnOrdered() {
//    // notification triggered when status becomes ORDERED
//
//    when(orderRepository.save(any(Order.class))).thenReturn(order);
//
//    orderService.updateOrderStatus(order, OrderStatus.ORDERED);
//
//    verify(notificationService, times(1)).notifyOrderCreated(any());
//  }
//
//  @Test
//  void noNotifyIfNotOrdered() {
//    // no notification if status is not ORDERED
//
//    when(orderRepository.save(any(Order.class))).thenReturn(order);
//
//    orderService.updateOrderStatus(order, OrderStatus.PREPARING);
//
//    verify(notificationService, times(0)).notifyOrderCreated(any());
//  }
//
//  @Test
//  void notifiesOnlyOnce() {
//    // notification triggered only once when status becomes ORDERED
//
//    when(orderRepository.save(any(Order.class))).thenReturn(order);
//
//    orderService.updateOrderStatus(order, OrderStatus.ORDERED);
//
//    verify(notificationService, times(1)).notifyOrderCreated(any());
//  }
//
//  @Test
//  void sendsCorrectData() {
//    // notification contains correct order data
//
//    when(orderRepository.save(any(Order.class))).thenReturn(order);
//
//    orderService.updateOrderStatus(order, OrderStatus.ORDERED);
//
//    verify(notificationService)
//        .notifyOrderCreated(argThat(event -> event.getOrderId().equals(order.getId())
//            && event.getTableNumber().equals(order.getTableNumber())));
//  }
}
