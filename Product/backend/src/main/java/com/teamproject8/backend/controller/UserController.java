package com.teamproject8.backend.controller;

import com.teamproject8.backend.models.AuthRequest;
import com.teamproject8.backend.models.Customer;
import com.teamproject8.backend.models.UserInfo;
import com.teamproject8.backend.service.JwtService;
import com.teamproject8.backend.service.UserInfoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * API endpoints controller for authentication.
 */
@RestController
@RequestMapping("/auth")
public class UserController {

  private final UserInfoService userInfoService;
  private final JwtService jwtService;
  private final AuthenticationManager authenticationManager;

  /**
   * Construct controller with injected dependencies.
   *
   * @param userInfoService UserInfoService dependency.
   * @param jwtService JwtService dependency.
   * @param authenticationManager AuthenticationManager dependency.
   */
  public UserController(
      UserInfoService userInfoService,
      JwtService jwtService,
      AuthenticationManager authenticationManager) {
    this.userInfoService = userInfoService;
    this.jwtService = jwtService;
    this.authenticationManager = authenticationManager;
  }

  /**
   * Add new customer to database.
   *
   * @param customer Customer details.
   * @return Response status.
   */
  @PostMapping("/register")
  public ResponseEntity<Void> registerCustomer(@RequestBody Customer customer) {
    customer.setRoles("ROLE_CUSTOMER");
    userInfoService.addUser(customer);
    return ResponseEntity.status(HttpStatus.CREATED).build();
  }

  /**
   * Get session token from existing user details.
   *
   * @param authRequest Authentication information.
   * @return Response status.
   */
  @PostMapping("/login")
  public ResponseEntity<String> loginUser(@RequestBody AuthRequest authRequest) {
    Authentication authentication = authenticationManager.authenticate(
        new UsernamePasswordAuthenticationToken(
            authRequest.getUsername(), authRequest.getPassword())
    );
    if (authentication.isAuthenticated()) {
      return ResponseEntity.ok(jwtService.generateToken(authRequest.getUsername()));
    } else {
      throw new UsernameNotFoundException("Invalid user request");
    }
  }
}
