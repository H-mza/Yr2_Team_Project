package com.teamproject8.backend.mapper;

import com.teamproject8.backend.dto.CustomerDto;
import com.teamproject8.backend.models.Customer;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Mapper for Customer, CustomerDto.
 */
@Component
public class CustomerMapper {

  /**
   * Map Customer to CustomerDto.
   *
   * @param customer Customer to map.
   * @return CustomerDto.
   */
  public CustomerDto toDto(Customer customer) {
    return new CustomerDto(
        customer.getId(),
        customer.getName(),
        customer.getEmail(),
        List.of(customer.getRoles().split(","))
    );
  }

  /**
   * Map CustomerDto to Customer.
   *
   * @param customerDto CustomerDto to map.
   * @return Customer.
   */
  public Customer toCustomer(CustomerDto customerDto) {
    Customer customer = new Customer();
    customer.setId(customerDto.getId());
    customer.setName(customerDto.getName());
    customer.setEmail(customerDto.getEmail());
    customer.setPassword(null);
    customer.setRoles(String.join(",", customerDto.getRoles()));
    return customer;
  }
}
