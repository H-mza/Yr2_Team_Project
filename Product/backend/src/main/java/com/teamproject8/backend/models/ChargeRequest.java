package com.teamproject8.backend.models;

import com.teamproject8.backend.models.enums.Currency;

/**
 * Represents a charge request to Stripe.
 */
public class ChargeRequest {

  private String description;
  private Double amount;
  private Long orderId;
  private Currency currency;
  private String stripeEmail;
  private String stripeToken;

  /**
   * No args constructor.
   */
  public ChargeRequest() {
  }

  public String getDescription() {
    return description;
  }

  public void setDescription(String description) {
    this.description = description;
  }

  public Double getAmount() {
    return amount;
  }

  public void setAmount(Double amount) {
    this.amount = amount;
  }

  public Currency getCurrency() {
    return currency;
  }

  public void setCurrency(Currency currency) {
    this.currency = currency;
  }

  public String getStripeEmail() {
    return stripeEmail;
  }

  public void setStripeEmail(String stripeEmail) {
    this.stripeEmail = stripeEmail;
  }

  public String getStripeToken() {
    return stripeToken;
  }

  public void setStripeToken(String stripeToken) {
    this.stripeToken = stripeToken;
  }

  public Long getOrderId() {
    return orderId;
  }

  public void setOrderId(Long orderId) {
    this.orderId = orderId;
  }
}
