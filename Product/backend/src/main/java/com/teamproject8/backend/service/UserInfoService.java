package com.teamproject8.backend.service;

import com.teamproject8.backend.models.UserInfo;
import com.teamproject8.backend.repository.UserInfoRepository;
import java.util.Optional;
import org.springframework.context.annotation.Lazy;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.rest.webmvc.ResourceNotFoundException;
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
  private final PasswordEncoder passwordEncoder;

  public UserInfoService(
      UserInfoRepository userInfoRepository,
      @Lazy PasswordEncoder passwordEncoder
  ) {
    this.userInfoRepository = userInfoRepository;
    this.passwordEncoder = passwordEncoder;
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
   * Delete a User by ID.
   *
   * @param id The User's ID.
   */
  public void delete(Long id) {
    get(id);
    userInfoRepository.deleteById(id);
  }

  public UserInfo updatePassword(Long id, String password) {

  }
}
