package com.teamproject8.backend.service;

import com.teamproject8.backend.dto.request.AuthRequest;
import com.teamproject8.backend.dto.request.RegisterRequest;
import com.teamproject8.backend.factory.UserFactory;
import com.teamproject8.backend.models.AdminStaff;
import com.teamproject8.backend.models.Customer;
import com.teamproject8.backend.models.KitchenStaff;
import com.teamproject8.backend.models.Staff;
import com.teamproject8.backend.models.UserInfo;
import com.teamproject8.backend.models.WaiterStaff;
import com.teamproject8.backend.repository.CustomerRepository;
import com.teamproject8.backend.repository.StaffRepository;
import com.teamproject8.backend.repository.UserInfoRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.context.annotation.Lazy;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.rest.webmvc.ResourceNotFoundException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * Service for performing operations on UserInfo repository.
 */
@Service
public class UserInfoService implements UserDetailsService {

  private final UserInfoRepository userInfoRepository;
  private final CustomerRepository customerRepository;
  private final StaffRepository staffRepository;
  private final PasswordEncoder passwordEncoder;
  private final AuthenticationManager authenticationManager;
  private final UserFactory userFactory;

  /**
   * Construct with dependencies.
   *
   * @param userInfoRepository UserInfoRepository dependency.
   * @param customerRepository CustomerRepository dependency.
   * @param staffRepository StaffRepository dependency.
   * @param passwordEncoder PasswordEncoder dependency.
   * @param authenticationManager AuthenticationManager dependency.
   * @param userFactory UserFactory dependency.
   */
  public UserInfoService(
      UserInfoRepository userInfoRepository,
      CustomerRepository customerRepository,
      StaffRepository staffRepository,
      @Lazy PasswordEncoder passwordEncoder,
      @Lazy AuthenticationManager authenticationManager,
      UserFactory userFactory
  ) {
    this.userInfoRepository = userInfoRepository;
    this.customerRepository = customerRepository;
    this.staffRepository = staffRepository;
    this.passwordEncoder = passwordEncoder;
    this.authenticationManager = authenticationManager;
    this.userFactory = userFactory;
  }

  /**
   * Adds a new user to the database with hashed password.
   * Checks for duplicate email before saving.
   *
   * @param user The user to add.
   * @throws DataIntegrityViolationException if the email is already registered.
   */
  public <T extends UserInfo> T addUser(T user) {
    if (userInfoRepository.findByEmail(user.getEmail()).isPresent()) {
      throw new DataIntegrityViolationException("Email already registered: " + user.getEmail());
    }
    user.setPassword(passwordEncoder.encode(user.getPassword()));
    return userInfoRepository.save(user);
  }

  /**
   * Update an existing user's password.
   *
   * @param user The user to update.
   * @param password The plaintext password.
   * @return The updated user.
   */
  public <T extends UserInfo> T updatePassword(T user, String password) {
    if (userInfoRepository.findByEmail(user.getEmail()).isEmpty()) {
      throw new UsernameNotFoundException("Email not registered: " + user.getEmail());
    }
    user.setPassword(passwordEncoder.encode(password));
    return userInfoRepository.save(user);
  }

  /**
   * Update display name for an existing user.
   *
   * @param user The user to update (must be managed / loaded from DB).
   * @param name The new display name.
   * @return The saved user.
   */
  public <T extends UserInfo> T updateDisplayName(T user, String name) {
    if (userInfoRepository.findById(user.getId()).isEmpty()) {
      throw new UsernameNotFoundException("User not found: " + user.getId());
    }
    user.setName(name);
    return userInfoRepository.save(user);
  }

  /**
   * Retrieves a user by their email.
   *
   * @param email The email of the user.
   * @return UserDetails.
   * @throws UsernameNotFoundException if no user exists with the given email.
   */
  @Override
  public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
    Optional<UserInfo> userInfo = userInfoRepository.findByEmail(email);
    if (userInfo.isEmpty()) {
      throw new UsernameNotFoundException("User not found with email: " + email);
    }
    UserDetails userDetails = new UserInfoDetails(userInfo.get());
    return new User(
        userDetails.getUsername(),
        userDetails.getPassword(),
        userDetails.getAuthorities()
    );
  }

  /**
   * Get a User by ID.
   *
   * @param id The User's ID.
   * @return The User.
   */
  public UserInfo get(Long id) {
    return userInfoRepository
        .findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("User doesn't exist"));
  }

  /**
   * Get a User by email.
   *
   * @param email The User's email.
   * @return The User.
   */
  public UserInfo get(String email) {
    return userInfoRepository
        .findByEmail(email)
        .orElseThrow(() -> new ResourceNotFoundException("User doesn't exist"));
  }

  /**
   * Get all Users with ROLE_CUSTOMER role.
   *
   * @return List of all Users with ROLE_CUSTOMER role.
   */
  public List<Customer> getAllCustomers() {
    return customerRepository.findAll();
  }

  /**
   * Get all Users with staff role (ROLE_ADMIN, ROLE_WAITER, ROLE_KITCHEN).
   *
   * @return List of all Users with staff role.
   */
  public List<Staff> getAllStaff() {
    return staffRepository.findAll();
  }

  /**
   * Delete a User by ID.
   *
   * @param id The User's ID.
   */
  public void delete(Long id) {
    get(id);
    userInfoRepository.deleteById(id);
  }

  /**
   * Register a new customer.
   *
   * @param registerRequest The register request containing name, email, password.
   * @return The new customer.
   */
  public Customer registerCustomer(RegisterRequest registerRequest) {
    Customer user = userFactory.customer(
        null,
        registerRequest.getName(),
        registerRequest.getEmail(),
        registerRequest.getPassword()
    );
    return addUser(user);
  }

  /**
   * Register a new waiter.
   *
   * @param registerRequest The register request containing name, email, password.
   * @return The new waiter.
   */
  public WaiterStaff registerWaiterStaff(RegisterRequest registerRequest) {
    WaiterStaff user = userFactory.waiter(
        null,
        registerRequest.getName(),
        registerRequest.getEmail(),
        registerRequest.getPassword(),
        false
    );
    return addUser(user);
  }

  /**
   * Register a new kitchen staff.
   *
   * @param registerRequest The register request containing name, email, password.
   * @return The new kitchen staff.
   */
  public KitchenStaff registerKitchenStaff(RegisterRequest registerRequest) {
    KitchenStaff user = userFactory.kitchen(
        null,
        registerRequest.getName(),
        registerRequest.getEmail(),
        registerRequest.getPassword(),
        false
    );
    return addUser(user);
  }

  /**
   * Register a new admin staff.
   *
   * @param registerRequest The register request containing name, email, password.
   * @return The new admin staff.
   */
  public AdminStaff registerAdminStaff(RegisterRequest registerRequest) {
    AdminStaff user = userFactory.admin(
        null,
        registerRequest.getName(),
        registerRequest.getEmail(),
        registerRequest.getPassword(),
        false
    );
    return addUser(user);
  }

  /**
   * Check if a user's credentials are authenticated.
   *
   * @param authRequest The AuthRequest containing username and password.
   * @return True if the user is authenticated.
   */
  public boolean isAuthenticated(AuthRequest authRequest) {
    Authentication authentication = authenticationManager.authenticate(
        new UsernamePasswordAuthenticationToken(
            authRequest.getUsername(), authRequest.getPassword()));
    return authentication.isAuthenticated();
  }
}
