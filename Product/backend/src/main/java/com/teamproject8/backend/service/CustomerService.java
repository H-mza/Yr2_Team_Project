package com.teamproject8.backend.service;

import java.util.List;
import org.springframework.stereotype.Service;
import com.teamproject8.backend.models.Customer;
import com.teamproject8.backend.models.Order;
import com.teamproject8.backend.models.UserInfo;
import com.teamproject8.backend.repository.UserInfoRepository;

@Service
public class CustomerService {
  private final UserInfoRepository userInfoRepository;

  public CustomerService(UserInfoRepository userInfoRepository) {
    this.userInfoRepository = userInfoRepository;
  }

  public List<Order> getOrdersByCustomerId(Long customerId) {
    UserInfo user = userInfoRepository.findById(customerId).orElseThrow();

    if (!(user instanceof Customer customer)) {
      throw new RuntimeException("User is not a customer");
    }

    return customer.getOrders();
  }
}
