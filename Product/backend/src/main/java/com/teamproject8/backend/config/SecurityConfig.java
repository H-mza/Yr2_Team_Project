package com.teamproject8.backend.config;

import com.teamproject8.backend.filter.JwtAuthFilter;
import java.util.List;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

/**
 * Security configuration for endpoint access.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

  private final JwtAuthFilter jwtAuthFilter;

  /**
   * Construct with injected dependencies.
   *
   * @param jwtAuthFilter JwtAuthFilter instance.
   */
  public SecurityConfig(JwtAuthFilter jwtAuthFilter) {
    this.jwtAuthFilter = jwtAuthFilter;
  }

  /**
   * Main security configuration.
   * Defines endpoint access rules and JWT filter setup.
   *
   * @param http Http request security configuration.
   * @return SecurityFilterChain instance.
   * @throws Exception if failed.
   */
  @Bean
  public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

    http
        .cors(cors -> cors.configurationSource(corsConfigurationSource()))
        .csrf(csrf -> csrf.disable())
        .authorizeHttpRequests(auth -> auth

            // Public: Authentication endpoints
            .requestMatchers("/auth/login", "/auth/register", "/auth/generateToken").permitAll()

            // Public: Menu browsing (GET only)
            .requestMatchers(HttpMethod.GET, "/menu-item/**").permitAll()
            .requestMatchers(HttpMethod.GET, "/menu-category/**").permitAll()
            .requestMatchers(HttpMethod.GET, "/dietary-restriction/**").permitAll()
            .requestMatchers(HttpMethod.GET, "/allergen/**").permitAll()

            // Protected: User-specific
            .requestMatchers("/auth/user/**").hasAuthority("ROLE_USER")
            // Protected: Waiter-specific
            .requestMatchers("/auth/waiter/**").hasAuthority("ROLE_WAITER")

            // Protected: Write operations (menu-item)
            .requestMatchers(HttpMethod.POST, "/menu-item/**").authenticated()
            .requestMatchers(HttpMethod.PUT, "/menu-item/**").authenticated()
            .requestMatchers(HttpMethod.PATCH, "/menu-item/**").authenticated()
            .requestMatchers(HttpMethod.DELETE, "/menu-item/**").authenticated()

            // Protected: Write operations (menu-category)
            .requestMatchers(HttpMethod.POST, "/menu-category/**").authenticated()
            .requestMatchers(HttpMethod.PUT, "/menu-category/**").authenticated()
            .requestMatchers(HttpMethod.DELETE, "/menu-category/**").authenticated()

            // All other endpoints require authentication
            .anyRequest().authenticated()
        )
        .sessionManagement(sess -> sess.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

    return http.build();
  }
  //  @Bean
//  public SecurityFilterChain securityFilterChain(
//      HttpSecurity http,
//      UserDetailsService userDetailsService,
//      AuthenticationProvider authenticationProvider) throws Exception {
//    http
//        // Enable CORS
//        .cors(cors -> cors.configurationSource(corsConfigurationSource()))
//
//        // Disable CSRF (JWT is stateless)
//        .csrf(csrf -> csrf.disable())
//
//        // Configure endpoint authorization
//        .authorizeHttpRequests(auth -> auth
//
//            // Public: Authentication endpoints
//            .requestMatchers("/auth/login", "/auth/register", "/auth/generateToken").permitAll()
//
//            // Public: Menu browsing (GET only)
//            .requestMatchers(HttpMethod.GET, "/menu-item/**").permitAll()
//            .requestMatchers(HttpMethod.GET, "/menu-category/**").permitAll()
//            .requestMatchers(HttpMethod.GET, "/dietary-restriction/**").permitAll()
//            .requestMatchers(HttpMethod.GET, "/allergen/**").permitAll()
//
//            // Protected: User-specific
//            .requestMatchers("/auth/user/**").hasAuthority("ROLE_USER")
//
//            // Protected: Waiter-specific
//            .requestMatchers("/auth/waiter/**").hasAuthority("ROLE_WAITER")
//
//            // Protected: Write operations (menu-item)
//            .requestMatchers(HttpMethod.POST, "/menu-item/**").authenticated()
//            .requestMatchers(HttpMethod.PUT, "/menu-item/**").authenticated()
//            .requestMatchers(HttpMethod.PATCH, "/menu-item/**").authenticated()
//            .requestMatchers(HttpMethod.DELETE, "/menu-item/**").authenticated()
//
//            // Protected: Write operations (menu-category)
//            .requestMatchers(HttpMethod.POST, "/menu-category/**").authenticated()
//            .requestMatchers(HttpMethod.PUT, "/menu-category/**").authenticated()
//            .requestMatchers(HttpMethod.DELETE, "/menu-category/**").authenticated()
//
//            // All other endpoints require authentication
//            .anyRequest().authenticated())
//
//        // Stateless session (JWT)
//        .sessionManagement(sess -> sess.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
//
//        // Authentication provider
//        .authenticationProvider(authenticationProvider)
//
//        // Add JWT filter
//        .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);
//
//    return http.build();
//  }

  /**
   * Password encoder bean (uses BCrypt hashing).
   * Critical for secure password storage.
   *
   * @return PasswordEncoder instance.
   */
  @Bean
  public PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
  }

  /**
   * Authentication provider configuration.
   * Links UserDetailsService and PasswordEncoder.
   *
   * @param userDetailsService UserDetailsService dependency.
   * @return AuthenticationProvider instance.
   */
  @Bean
  public AuthenticationProvider authenticationProvider(UserDetailsService userDetailsService) {
    DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
    provider.setPasswordEncoder(passwordEncoder());
    return provider;
  }


  /**
   * Authentication manager bean.
   * Required for programmatic authentication (e.g., in /generateToken).
   *
   * @param config AuthenticationConfiguration instance.
   * @return AuthenticationManager instance.
   */
  @Bean
  public AuthenticationManager authenticationManager(
      AuthenticationConfiguration config) throws Exception {
    return config.getAuthenticationManager();
  }

  /**
   * CORS configuration.
   *
   * @return CorsConfigurationSource instance.
   */
  @Bean
  public CorsConfigurationSource corsConfigurationSource() {

    CorsConfiguration config = new CorsConfiguration();

    config.setAllowedOrigins(List.of("http://localhost:5173"));
    // Change to your frontend URL

    config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));

    config.setAllowedHeaders(List.of("*"));
    config.setAllowCredentials(true);

    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();

    source.registerCorsConfiguration("/**", config);

    return source;
  }
}
