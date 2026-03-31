package com.teamproject8.backend.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Controller for serving frontend.
 */
@Controller
public class WebController {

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
  public String customer() {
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
  public String waiter() {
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
  public String kitchen() {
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
  public String admin() {
    return "redirect:/waiter/manager-dashboard";
  }
}
