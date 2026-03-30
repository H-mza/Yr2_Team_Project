package com.teamproject8.backend.service;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.teamproject8.backend.models.Customer;
import com.teamproject8.backend.models.Order;
import com.teamproject8.backend.repository.CustomerRepository;

@Service
public class CustomerService {
  @Autowired
  private CustomerRepository customerRepository;
  
  public List<Order> getOrdersByCustomerId(Long customerId) {
    Customer customer = customerRepository.findById(customerId).orElseThrow();

    return customer.getOrders();
  }
}
