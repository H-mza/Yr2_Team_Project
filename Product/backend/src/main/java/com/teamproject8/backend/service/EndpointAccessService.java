package com.teamproject8.backend.service;

import com.teamproject8.backend.models.AdminStaff;
import com.teamproject8.backend.models.Customer;
import com.teamproject8.backend.models.KitchenStaff;
import com.teamproject8.backend.models.UserInfo;
import com.teamproject8.backend.models.WaiterStaff;
import com.teamproject8.backend.repository.UserInfoRepository;
import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Service to verify authentication for endpoints.
 */
@Service
public class EndpointAccessService {

  private final UserInfoRepository userInfoRepository;

  /**
   * Construct with dependencies.
   *
   * @param userInfoRepository UserInfoRepository dependency.
   */
  public EndpointAccessService(UserInfoRepository userInfoRepository) {
    this.userInfoRepository = userInfoRepository;
  }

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

  private <T extends UserInfo> T getUser(
      Authentication authentication,
      String role,
      Class<T> type
  ) {
    boolean isUser = authentication.getAuthorities().stream()
        .anyMatch(a -> List.of(role)
            .contains(a.getAuthority()));
    if (!isUser) {
      throw new UsernameNotFoundException("User is not a " + type.getName());
    }
    UserDetails userDetails = (UserDetails) authentication.getPrincipal();
    UserInfo user = userInfoRepository.findByEmail(userDetails.getUsername()).get();
    return type.cast(user);
  }

  public Customer getCustomer(
      Authentication authentication
  ) {
    return getUser(authentication, "ROLE_CUSTOMER", Customer.class);
  }

  public WaiterStaff getWaiter(
      Authentication authentication
  ) {
    return getUser(authentication, "ROLE_WAITER", WaiterStaff.class);
  }

  public KitchenStaff getKitchen(
      Authentication authentication
  ) {
    return getUser(authentication, "ROLE_KITCHEN", KitchenStaff.class);
  }

  public AdminStaff getAdmin(
      Authentication authentication
  ) {
    return getUser(authentication, "ROLE_ADMIN", AdminStaff.class);
  }
}
