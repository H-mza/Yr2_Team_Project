package com.teamproject8.backend.service;

import java.util.Optional;

import org.springframework.context.annotation.Lazy;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.teamproject8.backend.models.UserInfo;
import com.teamproject8.backend.repository.UserInfoRepository;

/**
 * Service for performing operations on UserInfo repository.
 */
@Service
public class UserInfoService implements UserDetailsService {

  private final UserInfoRepository repository;
  private final PasswordEncoder passwordEncoder;

  public UserInfoService(UserInfoRepository repository, @Lazy PasswordEncoder passwordEncoder) {
    this.repository = repository;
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
    if (repository.findByEmail(user.getEmail()).isPresent()) {
      throw new DataIntegrityViolationException("Email already registered: " + user.getEmail());
    }
    user.setPassword(passwordEncoder.encode(user.getPassword()));
    return repository.save(user);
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
    Optional<UserInfo> userInfo = repository.findByEmail(email);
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
}
