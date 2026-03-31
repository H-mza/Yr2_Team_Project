package com.teamproject8.backend.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import com.teamproject8.backend.models.Customer;
import com.teamproject8.backend.models.Order;
import com.teamproject8.backend.models.WaiterStaff;
import com.teamproject8.backend.repository.CustomerRepository;
import com.teamproject8.backend.repository.OrderRepository;
import com.teamproject8.backend.repository.WaiterStaffRepository;
import jakarta.transaction.Transactional;

@SpringBootTest
@Transactional
@ActiveProfiles("test")
class CustomerServiceTest {
  @Autowired
  private CustomerService customerService;

  @Autowired
  private CustomerRepository customerRepository;

  @Autowired
  private OrderRepository orderRepository;

  @Autowired
  private WaiterStaffRepository waiterStaffRepository;

  // returns orders for valid customer
  @Test
  void getOrdersByCustomerId_success() {
    Customer customer = new Customer();
    customer.setName("Test");
    customer.setEmail("test@test.com");
    customer.setPassword("Password123");
    customer = customerRepository.save(customer);

    Order order = new Order();
    order.setTableNumber(1L);
    order.setCustomer(customer);
    order = orderRepository.save(order);
    customer.getOrders().add(order);

    List<Order> orders = customerService.getOrdersByCustomerId(customer.getId());
    assertEquals(1, orders.size());
    assertEquals(order.getId(), orders.get(0).getId());
  }

  // returns empty list when customer has no orders
  @Test
  void getOrdersByCustomerId_empty() {
    Customer customer = new Customer();
    customer.setName("Test");
    customer.setEmail("empty@test.com");
    customer.setPassword("Empty123");
    customer = customerRepository.save(customer);

    List<Order> orders = customerService.getOrdersByCustomerId(customer.getId());
    assertEquals(0, orders.size());
  }

  // throws when customer does not exist
  @Test
  void getOrdersByCustomerId_notFound() {
    assertThrows(RuntimeException.class, () -> {
      customerService.getOrdersByCustomerId(999L);
    });
  }

  // throws when user is not a customer
  @Test
  void getOrdersByCustomerId_notCustomer() {
    WaiterStaff waiter = new WaiterStaff();
    waiter.setName("Waiter");
    waiter.setEmail("waiter@test.com");
    waiter.setPassword("Password123");
    waiter.setOnShift(true);

    waiter = waiterStaffRepository.save(waiter);

    Long waiterId = waiter.getId();

    assertThrows(RuntimeException.class, () -> {
      customerService.getOrdersByCustomerId(waiterId);
    });
  }
}
