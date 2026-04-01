package com.teamproject8.backend.controller;

import com.teamproject8.backend.service.EndpointAccessService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Controller for serving frontend.
 */
@Controller
public class WebController {

  private final EndpointAccessService endpointAccessService;

  /**
   * Construct with dependencies.
   *
   * @param endpointAccessService EndpointAccessService dependency.
   */
  public WebController(EndpointAccessService endpointAccessService) {
    this.endpointAccessService = endpointAccessService;
  }

  /**
   * Base URL mapping.
   * Redirects to customer frontend.
   *
   * @return redirect to customer frontend.
   */
  @RequestMapping("/")
  public String base() {
    return "redirect:/customer";
  }

  /**
   * Customer frontend mapping.
   * Includes any /customer/** path.
   * Excludes file paths e.g. /customer/logo.png
   *
   * @return path to customer frontend.
   */
  @RequestMapping({"/customer", "/customer/", "/customer/{path:[^\\.]*}"})
  public String customer(
      Authentication authentication
  ) {
    return "forward:/customer/index.html";
  }

  /**
   * Waiter frontend mapping.
   * Includes any /waiter/** path.
   * Excludes file paths e.g. /waiter/logo.png
   *
   * @return path to waiter frontend.
   */
  @RequestMapping({"/waiter", "/waiter/", "/waiter/{path:[^\\.]*}"})
  public String waiter(
      Authentication authentication
  ) {
    return "forward:/waiter/index.html";
  }

  /**
   * Kitchen frontend mapping.
   * Includes any /kitchen/** path.
   * Excludes file paths e.g. /kitchen/logo.png
   *
   * @return redirect to admin frontend.
   */
  @RequestMapping({"/kitchen", "/kitchen/", "/kitchen/{path:[^\\.]*}"})
  public String kitchen(
      Authentication authentication
  ) {
    if (authentication == null) {
      return "redirect:/waiter/kitchen-login";
    }
    try {
      endpointAccessService.getKitchen(authentication);
    } catch (Exception e) {
      return "redirect:/waiter/kitchen-login";
    }
    return "redirect:/waiter/kitchen-dashboard";
  }

  /**
   * Admin frontend mapping.
   * Includes any /admin/** and any /manager/** path.
   * Excludes file paths e.g. /admin/logo.png
   *
   * @return redirect to admin frontend.
   */
  @RequestMapping({
      "/admin", "/admin/", "/admin/{path:[^\\.]*}",
      "/manager", "/manager/", "/manager/{path:[^\\.]*}"
  })
  public String admin(
      Authentication authentication
  ) {
    if (authentication == null) {
      return "redirect:/waiter/manager-login";
    }
    try {
      endpointAccessService.getAdmin(authentication);
    } catch (Exception e) {
      return "redirect:/waiter/manager-login";
    }
    return "redirect:/waiter/manager-dashboard";
  }
}
