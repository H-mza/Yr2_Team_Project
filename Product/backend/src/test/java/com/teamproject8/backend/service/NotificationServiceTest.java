package com.teamproject8.backend.service;

import com.teamproject8.backend.dto.events.OrderReadyEvent;
import com.teamproject8.backend.factory.UserFactory;
import com.teamproject8.backend.mapper.OrderMapper;
import com.teamproject8.backend.models.Customer;
import com.teamproject8.backend.models.KitchenStaff;
import com.teamproject8.backend.models.Order;
import com.teamproject8.backend.models.WaiterStaff;
import com.teamproject8.backend.models.enums.OrderStatus;
import com.teamproject8.backend.repository.MenuItemRepository;
import com.teamproject8.backend.repository.OrderRepository;
import com.teamproject8.backend.repository.UserInfoRepository;
import com.teamproject8.backend.repository.WaiterStaffRepository;
import com.teamproject8.backend.sse.SseChannel;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

/**
 * Unit tests for NotificationService.
 */
@SpringBootTest
@Transactional
@ActiveProfiles("test")
class NotificationServiceTest {

  @Autowired
  private NotificationService notificationService;

  @Autowired
  private UserInfoService userInfoService;
  @Autowired
  private UserFactory userFactory;

  @Autowired
  private OrderRepository orderRepository;
  @Autowired
  private UserInfoRepository userInfoRepository;
  @Autowired
  private WaiterStaffRepository waiterStaffRepository;

  @Autowired
  private MenuItemService menuItemService;
  @Autowired
  private OrderMenuItemService orderMenuItemService;

  @Autowired
  private OrderService orderService;
  @Autowired
  private OrderMapper orderMapper;

  private Customer customer;
  private Order order;

  @BeforeEach
  void beforeEach() {
    customer = userInfoService.addUser(
        userFactory.customer(
            null,
            "Name",
            "customer@example.com",
            "Password123"
        )
    );

    order = new Order();
    order.setStatus(OrderStatus.ORDERED);
    order.setCustomer(customer);
    order = orderRepository.save(order);
  }

  @Test
  void sendsEventToSubscribers() throws Exception {
    // notification is sent to subscribers

    NotificationService spyNotificationService = Mockito.spy(notificationService);

    SseChannel<Customer> mockChannel = Mockito.mock(SseChannel.class);
    Mockito.doReturn(mockChannel).when(spyNotificationService).getCustomerChannel();

    // inject spy NotificationService
    OrderService testOrderService = new OrderService(
        orderRepository,
        menuItemService,
        orderMenuItemService,
        waiterStaffRepository,
        orderMapper,
        spyNotificationService
    );
    testOrderService.updateOrderStatus(order, OrderStatus.READY);

    // wait 1 second
    Mockito.verify(mockChannel, Mockito.timeout(1000))
        .notify(
            Mockito.argThat(c -> c.getId().equals(customer.getId())),
            Mockito.eq("order-ready"),
            Mockito.argThat(event -> event instanceof OrderReadyEvent &&
                ((OrderReadyEvent) event).orderDto().id().equals(order.getId())));
  }

  @Test
  void handlesNoSubscribers() {
    // no error when no subscribers

    NotificationService spyNotificationService = Mockito.spy(notificationService);

    SseChannel<Customer> mockCustomerChannel = Mockito.mock(SseChannel.class);
    SseChannel<WaiterStaff> mockWaiterChannel = Mockito.mock(SseChannel.class);
    SseChannel<KitchenStaff> mockKitchenChannel = Mockito.mock(SseChannel.class);

    Mockito.doReturn(mockCustomerChannel).when(spyNotificationService).getCustomerChannel();
    Mockito.doReturn(mockWaiterChannel).when(spyNotificationService).getWaiterChannel();
    Mockito.doReturn(mockKitchenChannel).when(spyNotificationService).getKitchenChannel();

    // inject spy NotificationService
    OrderService testOrderService = new OrderService(
        orderRepository,
        menuItemService,
        orderMenuItemService,
        waiterStaffRepository,
        orderMapper,
        spyNotificationService
    );
    testOrderService.updateOrderStatus(order, OrderStatus.READY);

    Mockito.verify(mockCustomerChannel, Mockito.timeout(1000))
        .notify(Mockito.any(), Mockito.anyString(), Mockito.any());
    Mockito.verify(mockWaiterChannel, Mockito.timeout(1000))
        .notifyAll(Mockito.anyString(), Mockito.any());
    Mockito.verify(mockKitchenChannel, Mockito.timeout(1000))
        .notifyAll(Mockito.anyString(), Mockito.any());
  }
}
