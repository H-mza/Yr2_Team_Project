package com.teamproject8.backend.service;

import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.Charge;
import com.teamproject8.backend.models.ChargeRequest;
import jakarta.annotation.PostConstruct;
import java.util.HashMap;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Service for handling Stripe payment charges.
 */
@Service
public class StripeService {

  @Value("${stripe.secret-key}")
  private String secretKey;

  @PostConstruct
  public void init() {
    Stripe.apiKey = secretKey;
  }

  /**
   * Create a payment charge.
   *
   * @param chargeRequest ChargeRequest instance.
   * @return Charge instance.
   * @throws StripeException if failed to create Charge.
   */
  public Charge charge(ChargeRequest chargeRequest) throws StripeException {

    Map<String, Object> chargeParams = new HashMap<>();
    chargeParams.put("amount", chargeRequest.getAmount());
    chargeParams.put("currency", chargeRequest.getCurrency());
    chargeParams.put("description", chargeRequest.getDescription());
    chargeParams.put("source", chargeRequest.getStripeToken());

    return Charge.create(chargeParams);
  }
}
