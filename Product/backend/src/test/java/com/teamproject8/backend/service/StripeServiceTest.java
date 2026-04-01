package com.teamproject8.backend.service;

import com.stripe.exception.CardException;
import com.stripe.exception.StripeException;
import com.stripe.model.Charge;
import com.teamproject8.backend.dto.request.ChargeRequest;
import com.teamproject8.backend.models.enums.Currency;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for StripeService.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@Transactional
@ActiveProfiles("test")
class StripeServiceTest {

  @Autowired
  private StripeService stripeService;

  @Test
  void charge_ValidCard_ReturnsCharge() throws StripeException {

    ChargeRequest request = new ChargeRequest();
    request.setAmount(100L);
    request.setCurrency(Currency.gbp);
    request.setDescription("Valid charge");
    request.setStripeToken("tok_visa");
    request.setOrderId(123L);

    Charge charge = stripeService.charge(request);

    assertNotNull(charge);
    assertEquals("succeeded", charge.getStatus());
    assertEquals(100L, charge.getAmount());
    assertEquals(Currency.gbp.name(), charge.getCurrency());
    assertEquals(123L, Long.valueOf(charge.getMetadata().get("orderId")));
  }

  @Test
  void charge_DeclinedCard_ThrowsCardException() throws StripeException {

    ChargeRequest request = new ChargeRequest();
    request.setAmount(1000L);
    request.setCurrency(Currency.gbp);
    request.setDescription("Declined charge");
    request.setStripeToken("tok_chargeDeclined");
    request.setOrderId(123L);

    CardException exception = assertThrows(CardException.class, () -> {
      stripeService.charge(request);
    });

    assertTrue(exception.getMessage().contains("declined"));
  }
}
