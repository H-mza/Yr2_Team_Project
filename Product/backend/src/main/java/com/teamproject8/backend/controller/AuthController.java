package com.teamproject8.backend.controller;

import com.teamproject8.backend.dto.CustomerDto;
import com.teamproject8.backend.dto.LoginResponseDto;
import com.teamproject8.backend.dto.StaffDto;
import com.teamproject8.backend.dto.UserInfoDto;
import com.teamproject8.backend.dto.request.RegisterRequest;
import com.teamproject8.backend.factory.UserFactory;
import com.teamproject8.backend.mapper.UserInfoMapper;
import com.teamproject8.backend.models.AdminStaff;
import com.teamproject8.backend.models.AuthRequest;
import com.teamproject8.backend.models.Customer;
import com.teamproject8.backend.models.KitchenStaff;
import com.teamproject8.backend.models.WaiterStaff;
import com.teamproject8.backend.repository.UserInfoRepository;
import com.teamproject8.backend.service.JwtService;
import com.teamproject8.backend.service.UserInfoService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.validation.annotation.Validated;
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
@Validated
public class AuthController {

  private final UserInfoService userInfoService;
  private final JwtService jwtService;
  private final AuthenticationManager authenticationManager;
  private final UserInfoRepository userInfoRepository;
  private final UserInfoMapper userInfoMapper;
  private final UserFactory userFactory;

  /**
   * Construct controller with injected dependencies.
   *
   * @param userInfoService UserInfoService dependency.
   * @param jwtService JwtService dependency.
   * @param authenticationManager AuthenticationManager dependency.
   * @param userInfoRepository UserInfoRepository dependency.
   * @param userInfoMapper UserInfoMapper dependency.
   * @param userFactory UserFactory dependency.
   */
  public AuthController(
      UserInfoService userInfoService,
      JwtService jwtService,
      AuthenticationManager authenticationManager,
      UserInfoRepository userInfoRepository,
      UserInfoMapper userInfoMapper,
      UserFactory userFactory
  ) {
    this.userInfoService = userInfoService;
    this.jwtService = jwtService;
    this.authenticationManager = authenticationManager;
    this.userInfoRepository = userInfoRepository;
    this.userInfoMapper = userInfoMapper;
    this.userFactory = userFactory;
  }

  /**
   * Add new customer to database.
   *
   * @param registerRequest The register request data.
   * @return Response status.
   */
  @PostMapping("/register/customer")
  public ResponseEntity<CustomerDto> registerCustomer(
      @Valid @RequestBody RegisterRequest registerRequest) {
    Customer customer = userFactory.customer(
        null,
        registerRequest.getName(),
        registerRequest.getEmail(),
        registerRequest.getPassword()
    );
    customer = userInfoService.addUser(customer);
    return ResponseEntity.ok(userInfoMapper.toDto(customer));
  }

  /**
   * Add new waiter staff to database.
   *
   * @param registerRequest The register request data.
   * @return Response status.
   */
  @PostMapping("/register/staff/waiter")
  public ResponseEntity<StaffDto> registerWaiterStaff(
      @Valid @RequestBody RegisterRequest registerRequest) {
    WaiterStaff waiter = userFactory.waiter(
        null,
        registerRequest.getName(),
        registerRequest.getEmail(),
        registerRequest.getPassword(),
        false
    );
    waiter = userInfoService.addUser(waiter);
    return ResponseEntity.ok(userInfoMapper.toDto(waiter));
  }

  /**
   * Add new kitchen staff to database.
   *
   * @param registerRequest The register request data.
   * @return Response status.
   */
  @PostMapping("/register/staff/kitchen")
  public ResponseEntity<StaffDto> registerKitchenStaff(
      @Valid @RequestBody RegisterRequest registerRequest) {
    KitchenStaff kitchen = userFactory.kitchen(
        null,
        registerRequest.getName(),
        registerRequest.getEmail(),
        registerRequest.getPassword(),
        false
    );
    kitchen = userInfoService.addUser(kitchen);
    return ResponseEntity.ok(userInfoMapper.toDto(kitchen));
  }

  /**
   * Add new admin to database.
   *
   * @param registerRequest The register request data.
   * @return Response status.
   */
  @PostMapping("/register/staff/admin")
  public ResponseEntity<StaffDto> registerAdminStaff(
      @Valid @RequestBody RegisterRequest registerRequest) {
    AdminStaff admin = userFactory.admin(
        null,
        registerRequest.getName(),
        registerRequest.getEmail(),
        registerRequest.getPassword(),
        false
    );
    admin = userInfoService.addUser(admin);
    return ResponseEntity.ok(userInfoMapper.toDto(admin));
  }

  /**
   * Get session token from existing user details.
   *
   * @param authRequest Authentication information.
   * @return Response status.
   */
  @PostMapping("/login")
  public ResponseEntity<LoginResponseDto> loginUser(
      @Valid @RequestBody AuthRequest authRequest) {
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
