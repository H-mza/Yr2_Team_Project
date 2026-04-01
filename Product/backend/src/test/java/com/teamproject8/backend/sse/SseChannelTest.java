package com.teamproject8.backend.sse;

import com.teamproject8.backend.dto.OrderDto;
import com.teamproject8.backend.dto.SseDto;
import com.teamproject8.backend.models.Customer;
import com.teamproject8.backend.models.UserInfo;
import com.teamproject8.backend.models.enums.OrderStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc(addFilters = false)
@Transactional
@ActiveProfiles("test")
public class SseChannelTest {

  private class SseChannelThrows<T extends UserInfo> extends SseChannel<T> {
    @Override
    protected void send(SseEmitter emitter, Object event) throws IOException {
      throw new IOException();
    }
  }

  private SseChannel<Customer> sseChannel;
  private Customer customer;
  private SseDto event;

  @BeforeEach
  void beforeEach() {
    sseChannel = new SseChannel<>();

    customer = new Customer();
    customer.setEmail("email@example.com");
    customer.setName("Name");
    customer.setPassword("Password123");

    event = new SseDto("My event",
        new OrderDto(1L, null, null, 1L, false, OrderStatus.ORDERED, null, null, null, null));
  }

  @Test
  void subscribeTest() throws Exception {
    SseEmitter emitter = sseChannel.subscribe(customer);
    assertNotNull(emitter);
    assertNotNull(sseChannel.getEmitters().get(customer.getEmail()));
    assertEquals(1, sseChannel.getEmitters().get(customer.getEmail()).size());
  }

  @Test
  void notifyTest() throws Exception {
    sseChannel.subscribe(customer);
    assertDoesNotThrow(() -> sseChannel.notify(customer, event));
  }

  @Test
  void notifyAllTest() throws Exception {
    for (int i = 0; i < 10; i++) {
      Customer customer = new Customer();
      customer.setEmail("email" + i + "@example.com");
      customer.setName("Name " + i);
      customer.setPassword("Password123");
      sseChannel.subscribe(customer);
    }
    assertDoesNotThrow(() -> sseChannel.notifyAll(event));
  }

  @Test
  void notifyAllNoSubscribersTest() throws Exception {
    assertDoesNotThrow(() -> sseChannel.notifyAll(event));
  }

  @Test
  void notifyIOExceptionTest() {

    SseChannelThrows<Customer> throwsChannel = new SseChannelThrows<>();
    throwsChannel.subscribe(customer);
    throwsChannel.notify(customer, event);
    assertNull(throwsChannel.getEmitters().get(customer.getEmail()));
  }

  @Test
  void removeTest() throws Exception {
    SseEmitter emitter = sseChannel.subscribe(customer);
    emitter.complete();
    assertThrows(IllegalStateException.class,
        () -> sseChannel.notify(customer, event));
  }
}
