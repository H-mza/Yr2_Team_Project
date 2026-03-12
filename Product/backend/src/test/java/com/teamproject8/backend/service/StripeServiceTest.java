package com.teamproject8.backend.service;

import com.stripe.exception.CardException;
import com.stripe.exception.StripeException;
import com.stripe.model.Charge;
import com.teamproject8.backend.models.ChargeRequest;
import com.teamproject8.backend.models.enums.Currency;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for StripeService.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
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

    Charge charge = stripeService.charge(request);

    assertNotNull(charge);
    assertEquals("succeeded", charge.getStatus());
    assertEquals(100L, charge.getAmount().longValue());
    assertEquals(Currency.gbp.name(), charge.getCurrency());
  }

  @Test
  void charge_DeclinedCard_ThrowsCardException() throws StripeException {

    ChargeRequest request = new ChargeRequest();
    request.setAmount(1000L);
    request.setCurrency(Currency.gbp);
    request.setDescription("Declined charge");
    request.setStripeToken("tok_chargeDeclined");

    CardException exception = assertThrows(CardException.class, () -> {
      stripeService.charge(request);
    });

    assertTrue(exception.getMessage().contains("declined"));
  }
}
