package com.teamproject8.backend.service;

import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.Charge;
import com.teamproject8.backend.models.ChargeRequest;
import jakarta.annotation.PostConstruct;
import java.util.HashMap;
import java.util.Map;
import org.apache.logging.log4j.internal.annotation.SuppressFBWarnings;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Service for handling Stripe payment charges.
 */
@Service
public class StripeService {

  @Value("${stripe.secret-key}")
  private String secretKey;

  // Suppress SpotBugs warning.
  @SuppressFBWarnings("ST_WRITE_TO_STATIC_FROM_INSTANCE_METHOD")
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
    chargeParams.put("amount",
        (long) (100L * chargeRequest.getAmount())); // Convert to smallest unit
    chargeParams.put("currency", chargeRequest.getCurrency());
    chargeParams.put("description", chargeRequest.getDescription());
    chargeParams.put("source", chargeRequest.getStripeToken());

    Map<String, String> metadata = new HashMap<>();
    metadata.put("orderId", chargeRequest.getOrderId().toString());
    chargeParams.put("metadata", metadata);

    return Charge.create(chargeParams);
  }
}
