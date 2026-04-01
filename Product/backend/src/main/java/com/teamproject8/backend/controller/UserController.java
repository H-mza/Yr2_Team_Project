package com.teamproject8.backend.controller;

import com.teamproject8.backend.dto.CustomerDto;
import com.teamproject8.backend.dto.StaffDto;
import com.teamproject8.backend.dto.StaffSalesSummaryDto;
import com.teamproject8.backend.dto.UserInfoDto;
import com.teamproject8.backend.dto.request.UpdatePasswordRequest;
import com.teamproject8.backend.dto.request.UpdateProfileRequest;
import com.teamproject8.backend.mapper.CustomerMapper;
import com.teamproject8.backend.mapper.StaffMapper;
import com.teamproject8.backend.mapper.UserInfoMapper;
import com.teamproject8.backend.models.UserInfo;
import com.teamproject8.backend.models.enums.OrderStatus;
import com.teamproject8.backend.service.EndpointAccessService;
import com.teamproject8.backend.service.OrderService;
import com.teamproject8.backend.service.UserInfoService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * API endpoints controller for user operations.
 */
@RestController
@RequestMapping("/api/user")
public class UserController {

  private final UserInfoService userInfoService;
  private final OrderService orderService;
  private final EndpointAccessService endpointAccessService;
  private final UserInfoMapper userInfoMapper;
  private final CustomerMapper customerMapper;
  private final StaffMapper staffMapper;

  /**
   * Construct controller with injected dependencies.
   *
   * @param userInfoService UserInfoService dependency.
   * @param orderService OrderService dependency.
   * @param endpointAccessService EndpointAccessService dependency.
   * @param userInfoMapper UserInfoMapper dependency.
   * @param customerMapper CustomerMapper dependency.
   * @param staffMapper StaffMapper dependency.
   */
  public UserController(
      UserInfoService userInfoService,
      OrderService orderService,
      EndpointAccessService endpointAccessService,
      UserInfoMapper userInfoMapper,
      CustomerMapper customerMapper,
      StaffMapper staffMapper
  ) {
    this.userInfoService = userInfoService;
    this.orderService = orderService;
    this.endpointAccessService = endpointAccessService;
    this.userInfoMapper = userInfoMapper;
    this.customerMapper = customerMapper;
    this.staffMapper = staffMapper;
  }

  /**
   * List all staff accounts (admin only; enforced in security config).
   *
   * @return Staff members as DTOs.
   */
  @GetMapping("/staff")
  public ResponseEntity<List<StaffDto>> listStaff() {
    List<StaffDto> staff = userInfoService
        .getAllStaff()
        .stream()
        .map(staffMapper::toDto)
        .toList();
    return ResponseEntity.ok(staff);
  }

  /**
   * Sales attributed to each waiter from {@link OrderStatus#COMPLETE} orders .
   * Admin only.
   *
   * @return List of rows.
   */
  @GetMapping("/staff/sales-summary")
  public ResponseEntity<List<StaffSalesSummaryDto>> staffSalesSummary() {
    List<Object[]> rows = orderService.summarizeSalesByWaiter(OrderStatus.COMPLETE);
    List<StaffSalesSummaryDto> out =
        rows.stream()
            .map(
                r ->
                    new StaffSalesSummaryDto(
                        (Long) r[0],
                        r[1] == null ? 0L : ((Number) r[1]).longValue(),
                        r[2] == null ? 0L : ((Number) r[2]).longValue()))
            .toList();
    return ResponseEntity.ok(out);
  }

  /**
   * List all customer accounts (admin only; enforced in security config).
   *
   * @return Customers as DTOs.
   */
  @GetMapping("/customers")
  public ResponseEntity<List<CustomerDto>> listCustomers() {
    List<CustomerDto> customers = userInfoService
            .getAllCustomers()
            .stream()
            .map(customerMapper::toDto)
            .toList();
    return ResponseEntity.ok(customers);
  }

  /**
   * Endpoint to delete users.
   *
   * @param id ID of user.
   * @return No content.
   */
  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(@PathVariable Long id) {
    userInfoService.delete(id);
    return ResponseEntity.noContent().build();
  }

  /**
   * Endpoint to update user password.
   *
   * @param id ID of user.
   * @param password Request params contains password = "...".
   * @param authentication Authentication instance.
   * @return Updated user.
   */
  @PostMapping("/{id}/password")
  public ResponseEntity<UserInfoDto> updatePassword(
      @PathVariable Long id,
      @RequestBody @Valid UpdatePasswordRequest password,
      Authentication authentication
  ) {

    try {
      endpointAccessService.getAdmin(authentication);
    } catch (UsernameNotFoundException e) {
      UserInfo user = endpointAccessService.getUser(authentication);
      if (!user.getId().equals(id)) {
        throw new BadCredentialsException(
            "Cannot update password of another customer");
      }
    }

    UserInfo user = userInfoService.get(id);
    return ResponseEntity.ok(userInfoMapper.toDto(
            userInfoService.updatePassword(user, password.getPassword())));
  }

  /**
   * Update display name (admin can update any user; others only themselves).
   *
   * @param id ID of user.
   * @param body New name.
   * @param authentication Authentication instance.
   * @return Updated user.
   */
  @PatchMapping("/{id}/profile")
  public ResponseEntity<UserInfoDto> updateProfile(
      @PathVariable Long id,
      @RequestBody @Valid UpdateProfileRequest body,
      Authentication authentication
  ) {

    UserInfo user = userInfoService.get(id);

    try {
      endpointAccessService.getAdmin(authentication);
    } catch (UsernameNotFoundException e) {
      if (!user.getEmail().equals(endpointAccessService.getEmail(authentication))) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
      }
    }

    return ResponseEntity.ok(userInfoMapper.toDto(
        userInfoService.updateDisplayName(user, body.getName())));
  }
}
