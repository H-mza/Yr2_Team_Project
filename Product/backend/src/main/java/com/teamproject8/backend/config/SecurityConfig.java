package com.teamproject8.backend.config;

import com.teamproject8.backend.filter.JwtAuthFilter;
import java.util.List;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.access.hierarchicalroles.RoleHierarchy;
import org.springframework.security.access.hierarchicalroles.RoleHierarchyImpl;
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
  private final UserDetailsService userDetailsService;

  /**
   * Construct with injected dependencies.
   *
   * @param jwtAuthFilter JwtAuthFilter instance.
   * @param userDetailsService UserDetailsService instance.
   */
  public SecurityConfig(JwtAuthFilter jwtAuthFilter, UserDetailsService userDetailsService) {
    this.jwtAuthFilter = jwtAuthFilter;
    this.userDetailsService = userDetailsService;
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
  public SecurityFilterChain securityFilterChain(
      HttpSecurity http, AuthenticationProvider authenticationProvider) throws Exception {

    http
        .cors(cors -> cors.configurationSource(corsConfigurationSource()))
        .csrf(csrf -> csrf.disable())
        .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()))
        .authorizeHttpRequests(auth -> auth

            // Allow CORS preflight requests across the app.
            // Browsers will send OPTIONS before POSTs that include headers like Authorization.
            .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

            // Public: Authentication endpoints (specific first)
            .requestMatchers("/api/auth/login", "/api/auth/register").permitAll()
            
            // Protected: Token verification (any authenticated user)
            .requestMatchers("/api/auth/verify").authenticated()

            // Public: Image resources
            .requestMatchers(HttpMethod.GET, "/target/images/**").permitAll()
            .requestMatchers(HttpMethod.GET, "/static/images/**").permitAll()

            // Public: Menu browsing (GET only)
            .requestMatchers(
                HttpMethod.GET,
                "/api/menu-item/**").permitAll()
            .requestMatchers(
                HttpMethod.GET,
                "/api/menu-category/**").permitAll()
            .requestMatchers(
                HttpMethod.GET,
                "/api/dietary-restriction/**").permitAll()
            .requestMatchers(
                HttpMethod.GET,
                "/api/allergen/**").permitAll()

            // Protected: Create staff account
            .requestMatchers(
                HttpMethod.POST,
                "/api/auth/register/staff/**"
            ).hasAuthority("ROLE_ADMIN")

            // Public: Create customer account
            .requestMatchers(
                HttpMethod.POST,
                "/api/auth/register/customer").permitAll()
            // Public: Log in
            .requestMatchers(
                HttpMethod.POST,
                "/api/auth/login").permitAll()

            // Protected: Write operations (menu-item) — waiters and managers
            .requestMatchers(
                HttpMethod.POST,
                "/api/menu-item/**").hasAnyAuthority("ROLE_WAITER", "ROLE_ADMIN")
            .requestMatchers(
                HttpMethod.PUT,
                "/api/menu-item/**").hasAnyAuthority("ROLE_WAITER", "ROLE_ADMIN")
            .requestMatchers(
                HttpMethod.PATCH,
                "/api/menu-item/**").hasAnyAuthority("ROLE_WAITER", "ROLE_ADMIN")
            .requestMatchers(
                HttpMethod.DELETE,
                "/api/menu-item/**").hasAnyAuthority("ROLE_WAITER", "ROLE_ADMIN")

            // Protected: Write operations (menu-category)
            .requestMatchers(
                HttpMethod.POST, "/api/menu-category/**")
            .hasAnyAuthority("ROLE_WAITER", "ROLE_KITCHEN", "ROLE_ADMIN")
            .requestMatchers(
                HttpMethod.PUT, "/api/menu-category/**")
            .hasAnyAuthority("ROLE_WAITER", "ROLE_KITCHEN", "ROLE_ADMIN")
            .requestMatchers(
                HttpMethod.DELETE, "/api/menu-category/**")
            .hasAnyAuthority("ROLE_WAITER", "ROLE_KITCHEN", "ROLE_ADMIN")

            // Protected: Write operations (dietary-restriction)
            .requestMatchers(
                HttpMethod.POST,
                "/api/dietary-restriction/**")
            .hasAnyAuthority("ROLE_WAITER", "ROLE_KITCHEN", "ROLE_ADMIN")
            .requestMatchers(
                HttpMethod.PUT,
                "/api/dietary-restriction/**")
            .hasAnyAuthority("ROLE_WAITER", "ROLE_KITCHEN", "ROLE_ADMIN")
            .requestMatchers(
                HttpMethod.DELETE,
                "/api/dietary-restriction/**")
            .hasAnyAuthority("ROLE_WAITER", "ROLE_KITCHEN", "ROLE_ADMIN")

            // Protected: Write operations (allergen)
            .requestMatchers(
                HttpMethod.POST,
                "/api/allergen/**").hasAnyAuthority("ROLE_WAITER", "ROLE_KITCHEN", "ROLE_ADMIN")
            .requestMatchers(
                HttpMethod.PUT,
                "/api/allergen/**").hasAnyAuthority("ROLE_WAITER", "ROLE_KITCHEN", "ROLE_ADMIN")
            .requestMatchers(
                HttpMethod.DELETE,
                "/api/allergen/**").hasAuthority("ROLE_WAITER")

            // Protected: Assign waiter to order
            .requestMatchers(
                HttpMethod.PATCH,
                "/api/order/*/waiter/*").hasAuthority("ROLE_WAITER")

            // Protected: Write operations (orderMenuItem)
            .requestMatchers(
                HttpMethod.PATCH, "/api/order-menu-item/**").hasAuthority("ROLE_WAITER")

            // Protected: GET orders
            .requestMatchers(
                HttpMethod.GET,
                "/api/customer/**").authenticated()

            // Public: Frontend static files and SPA routes
            .requestMatchers(
                "/customer/**",
                "/waiter/**",
                "/kitchen/**",
                "/admin/**",
                "/manager/**",
                "/assets/**",
                "/",
                "/index.html",
                "/*.js",
                "/*.css",
                "/*.ico",
                "/*.png",
                "/*.svg",
                "/*.json").permitAll()

            // Protected: GET checkout
            .requestMatchers(
                HttpMethod.GET,
                "/api/checkout/**").hasAuthority("ROLE_CUSTOMER")

            // Protected: SSE subscription (token query param or Bearer header)
            .requestMatchers(
                HttpMethod.GET,
                "/api/notifications/subscribe/**").authenticated()

            // Protected: List staff - admin
            .requestMatchers(
                HttpMethod.GET,
                "/api/user/staff/sales-summary").hasAuthority("ROLE_ADMIN")
            .requestMatchers(
                HttpMethod.GET,
                "/api/user/staff").hasAuthority("ROLE_ADMIN")
            .requestMatchers(
                HttpMethod.GET,
                "/api/user/customers").hasAuthority("ROLE_ADMIN")

            // Protected: Delete user - admin
            .requestMatchers(
                HttpMethod.DELETE,
                "/api/user/**").hasAuthority("ROLE_ADMIN")

            // Public: Image resources
            .requestMatchers(
                HttpMethod.GET,
                "/images/**"
            ).permitAll()
            
            // Protected: Customer creates alert (call waiter)
            .requestMatchers(
                HttpMethod.POST,
                "/api/alerts").authenticated()

            // Protected: Waiter or admin (alerts)
            .requestMatchers(
                HttpMethod.GET,
                "/api/alerts/open").hasAnyAuthority("ROLE_WAITER", "ROLE_ADMIN")
            .requestMatchers(
                HttpMethod.PUT,
                "/api/alerts/*/resolve").hasAnyAuthority("ROLE_WAITER", "ROLE_ADMIN")
            .requestMatchers(
                HttpMethod.PUT,
                "/api/alerts/*/notifyOthers").hasAnyAuthority("ROLE_WAITER", "ROLE_ADMIN")

            // All other endpoints require authentication
            .anyRequest().authenticated()
        )
        .sessionManagement(sess -> sess.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        .authenticationProvider(authenticationProvider())
        .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

    return http.build();
  }

  /**
   * Role hierarchy.
   * Admins can do anything waiters and kitchen staff can.
   *
   * @return RoleHierarchyImpl.
   */
  @Bean
  public RoleHierarchy roleHierarchy() {
    return RoleHierarchyImpl.fromHierarchy("""
            ROLE_ADMIN > ROLE_WAITER
            ROLE_ADMIN > ROLE_KITCHEN
            """);
  }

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
   * @return AuthenticationProvider instance.
   */
  @Bean
  public AuthenticationProvider authenticationProvider() {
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

    config.setAllowedOriginPatterns(List.of("*"));

    config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));

    config.setAllowedHeaders(List.of("*"));
    config.setAllowCredentials(true);

    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();

    source.registerCorsConfiguration("/**", config);

    return source;
  }
}
