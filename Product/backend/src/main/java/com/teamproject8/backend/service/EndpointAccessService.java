package com.teamproject8.backend.service;

import com.teamproject8.backend.models.Customer;
import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

/**
 * Service to verify authentication for endpoints.
 */
@Service
public class EndpointAccessService {

  /**
   * Check if the party accessing the endpoint is a staff member.
   *
   * @param authentication The authentication object.
   * @return True if is a staff member.
   */
  public boolean isStaff(
      Authentication authentication
  ) {
    return authentication.getAuthorities().stream()
        .anyMatch(a -> List.of("ROLE_WAITER", "ROLE_KITCHEN", "ROLE_ADMIN")
            .contains(a.getAuthority()));
  }

  /**
   * Check if the party accessing the endpoint is the expected customer.
   *
   * @param authentication The authentication object.
   * @return True if is the expected customer.
   */
  public boolean isMatchingCustomer(
      Authentication authentication,
      Customer customer
  ) {
    UserDetails userDetails = (UserDetails) authentication.getPrincipal();
    return customer.getEmail().equals(userDetails.getUsername());
  }

}
