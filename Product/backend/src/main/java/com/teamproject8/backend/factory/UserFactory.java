package com.teamproject8.backend.factory;

import com.teamproject8.backend.models.AdminStaff;
import com.teamproject8.backend.models.Customer;
import com.teamproject8.backend.models.KitchenStaff;
import com.teamproject8.backend.models.Staff;
import com.teamproject8.backend.models.UserInfo;
import com.teamproject8.backend.models.WaiterStaff;
import org.springframework.stereotype.Component;

/**
 * Factory responsible for creating UserInfos.
 */
@Component
public class UserFactory {

  /**
   * Constructor.
   */
  public UserFactory() {
  }

  /**
   * Initialise a UserInfo subclass with the given attributes.
   *
   * @param user UserInfo instance to initialise.
   * @param id ID of user.
   * @param name Name of user.
   * @param email Email of user.
   * @param password Password of user.
   * @param <T> Subclass of UserInfo.

   * @return Initialized UserInfo.
   */
  private <T extends UserInfo> T initUser(
      T user, Long id, String name, String email, String password) {
    user.setId(id);
    user.setName(name);
    user.setEmail(email);
    user.setPassword(password);
    return user;
  }

  /**
   * Initialise a Staff subclass with the given attributes.
   *
   * @param staff Staff instance to initialise.
   * @param id ID of staff.
   * @param name Name of staff.
   * @param email Email of staff.
   * @param password Password of staff.
   * @param <T> Subclass of Staff.

   * @return Initialized Staff.
   */
  private <T extends Staff> T initStaff(
      T staff, Long id, String name, String email, String password, boolean onShift) {
    initUser(staff, id, name, email, password);
    staff.setOnShift(onShift);
    return staff;
  }

  /**
   * Constructs an empty Customer.
   *
   * @return Customer.
   */
  public Customer customer() {
    Customer newCustomer = new Customer();
    newCustomer.setRoles("ROLE_CUSTOMER");
    return newCustomer;
  }

  /**
   * Constructs a Customer with the given attributes.
   *
   * @param id ID of user.
   * @param name Name of user.
   * @param email Email of user.
   * @param password Password of user.
   *
   * @return Customer.
   */
  public Customer customer(
      Long id, String name, String email, String password) {
    return initUser(customer(), id, name, email, password);
  }

  /**
   * Constructs an empty WaiterStaff.
   *
   * @return WaiterStaff.
   */
  public WaiterStaff waiter() {
    WaiterStaff newWaiter = new WaiterStaff();
    newWaiter.setRoles("ROLE_WAITER");
    return newWaiter;
  }

  /**
   * Constructs a WaiterStaff with the given attributes.
   *
   * @param id ID of user.
   * @param name Name of user.
   * @param email Email of user.
   * @param password Password of user.
   * @param onShift On shift status.
   *
   * @return WaiterStaff.
   */
  public WaiterStaff waiter(
      Long id, String name, String email, String password, boolean onShift) {
    return initStaff(waiter(), id, name, email, password, onShift);
  }

  /**
   * Constructs an empty KitchenStaff.
   *
   * @return KitchenStaff.
   */
  public KitchenStaff kitchen() {
    KitchenStaff newKitchen = new KitchenStaff();
    newKitchen.setRoles("ROLE_KITCHEN");
    return newKitchen;
  }

  /**
   * Constructs a KitchenStaff with the given attributes.
   *
   * @param id ID of user.
   * @param name Name of user.
   * @param email Email of user.
   * @param password Password of user.
   * @param onShift On shift status.
   *
   * @return KitchenStaff.
   */
  public KitchenStaff kitchen(
      Long id, String name, String email, String password, boolean onShift) {
    return initStaff(kitchen(), id, name, email, password, onShift);
  }

  /**
   * Constructs an empty AdminStaff.
   *
   * @return AdminStaff.
   */
  public AdminStaff admin() {
    AdminStaff newAdmin = new AdminStaff();
    newAdmin.setRoles("ROLE_ADMIN");
    return newAdmin;
  }

  /**
   * Constructs an AdminStaff with the given attributes.
   *
   * @param id ID of user.
   * @param name Name of user.
   * @param email Email of user.
   * @param password Password of user.
   * @param onShift On shift status.
   *
   * @return AdminStaff.
   */
  public AdminStaff admin(
      Long id, String name, String email, String password, boolean onShift) {
    return initStaff(admin(), id, name, email, password, onShift);
  }
}
