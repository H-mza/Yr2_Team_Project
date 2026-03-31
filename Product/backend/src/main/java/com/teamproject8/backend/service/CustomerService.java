package com.teamproject8.backend.service;

import com.teamproject8.backend.models.Customer;
import com.teamproject8.backend.models.Order;
import com.teamproject8.backend.models.UserInfo;
import com.teamproject8.backend.repository.UserInfoRepository;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * Service for handling customer operation.
 */
@Service
public class CustomerService {
  private final UserInfoRepository userInfoRepository;

  public CustomerService(UserInfoRepository userInfoRepository) {
    this.userInfoRepository = userInfoRepository;
  }

  /**
   * Retrieves orders for a given customer ID.
   *
   * @param customerId the ID of the customer
   * @return list of orders
   * @throws NoSuchElementException if user not found or not a customer
   */
  public List<Order> getOrdersByCustomerId(Long customerId) {
    UserInfo user = userInfoRepository.findById(customerId).orElseThrow();

    if (!(user instanceof Customer customer)) {
      throw new RuntimeException("User is not a customer");
    }

    return customer.getOrders();
  }
}
