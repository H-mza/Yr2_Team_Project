package com.teamproject8.backend.controller;

import com.teamproject8.backend.dto.CustomerDto;
import com.teamproject8.backend.dto.LoginResponseDto;
import com.teamproject8.backend.dto.UserInfoDto;
import com.teamproject8.backend.mapper.UserInfoMapper;
import com.teamproject8.backend.models.AuthRequest;
import com.teamproject8.backend.models.Customer;
import com.teamproject8.backend.repository.UserInfoRepository;
import com.teamproject8.backend.service.JwtService;
import com.teamproject8.backend.service.UserInfoService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.GetMapping;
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
  private final UserInfoRepository userInfoRepository;
  private final UserInfoMapper userInfoMapper;

  /**
   * Construct controller with injected dependencies.
   *
   * @param userInfoService UserInfoService dependency.
   * @param jwtService JwtService dependency.
   * @param authenticationManager AuthenticationManager dependency.
   * @param userInfoRepository UserInfoRepository dependency.
   * @param userInfoMapper UserInfoMapper dependency.
   */
  public UserController(
      UserInfoService userInfoService,
      JwtService jwtService,
      AuthenticationManager authenticationManager,
      UserInfoRepository userInfoRepository,
      UserInfoMapper userInfoMapper
  ) {
    this.userInfoService = userInfoService;
    this.jwtService = jwtService;
    this.authenticationManager = authenticationManager;
    this.userInfoRepository = userInfoRepository;
    this.userInfoMapper = userInfoMapper;
  }

  /**
   * Add new customer to database.
   *
   * @param customer Customer details.
   * @return Response status.
   */
  @PostMapping("/register")
  public ResponseEntity<CustomerDto> registerCustomer(
      @RequestBody Customer customer) {
    customer.setRoles("ROLE_CUSTOMER");
    customer = (Customer) userInfoService.addUser(customer);
    return ResponseEntity.ok((CustomerDto) userInfoMapper.toDto(customer));
  }

  /**
   * Get session token from existing user details.
   *
   * @param authRequest Authentication information.
   * @return Response status.
   */
  @PostMapping("/login")
  public ResponseEntity<LoginResponseDto> loginUser(
      @RequestBody AuthRequest authRequest) {
    Authentication authentication = authenticationManager.authenticate(
        new UsernamePasswordAuthenticationToken(
            authRequest.getUsername(), authRequest.getPassword())
    );
    if (authentication.isAuthenticated()) {

      UserInfoDto userInfoDto = userInfoMapper.toDto(
          userInfoRepository.findByEmail(authRequest.getUsername()).get());
      String token = jwtService.generateToken(authRequest.getUsername());
      return ResponseEntity.ok(new LoginResponseDto(userInfoDto, token));
    } else {
      throw new UsernameNotFoundException("Invalid user request");
    }
  }

  /**
   * Verify if user's token is valid.
   * This endpoint is protected, so if the request reaches here, the token is valid.
   *
   * @return Response status indicating token is valid.
   */
  @GetMapping("/verify")
  public ResponseEntity<String> verifyToken() {
    // If the JWT filter allowed this request through, the token is valid
    return ResponseEntity.ok("Token is valid");
  }
}
