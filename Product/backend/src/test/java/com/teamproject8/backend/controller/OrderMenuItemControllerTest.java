package com.teamproject8.backend.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;
import com.teamproject8.backend.dto.OrderMenuItemDto;
import com.teamproject8.backend.models.MenuItem;
import com.teamproject8.backend.models.Order;
import com.teamproject8.backend.models.OrderMenuItem;
import com.teamproject8.backend.repository.MenuItemRepository;
import com.teamproject8.backend.repository.OrderMenuItemRepository;
import com.teamproject8.backend.repository.OrderRepository;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc(addFilters = false)
@Transactional
@ActiveProfiles("test")
public class OrderMenuItemControllerTest {
  @Autowired
  private MockMvc mockMvc;
  @Autowired
  private ObjectMapper objectMapper;
  @Autowired
  private OrderMenuItemRepository omiRepository;
  @Autowired
  private MenuItemRepository menuItemRepository;
  @Autowired
  private OrderRepository orderRepository;

  private List<OrderMenuItem> storedOmis;

  @BeforeEach
  void beforeEach() {
    storedOmis = new ArrayList<>();
    MenuItem menuItem = new MenuItem();
    menuItem = menuItemRepository.save(menuItem);
    Order order = new Order();
    order = orderRepository.save(order);
    OrderMenuItem omi1 = new OrderMenuItem(order, menuItem, 1L);
    omi1.setCustomisation("Yes Pickles");
    omi1 = omiRepository.save(omi1);
    storedOmis.add(omi1);
  }

  @Test
  void setCustomisationTest() throws Exception {
    String customisation = "No pickles";
    OrderMenuItem omi = storedOmis.getFirst();
    omi.setCustomisation(customisation);

    Map<String, String> body = Map.of("customisation", customisation);

    MvcResult action = mockMvc.perform(MockMvcRequestBuilders
        .patch("/order-menu-item/" + omi.getId() + "/customisation")
        .contentType(MediaType.APPLICATION_JSON)
        .content(objectMapper.writeValueAsString(body)).accept(MediaType.APPLICATION_JSON))
        .andReturn();

    assertEquals(HttpStatus.OK.value(), action.getResponse().getStatus());

    OrderMenuItemDto omiDto =
        objectMapper.readValue(action.getResponse().getContentAsString(), OrderMenuItemDto.class);

    assertEquals(omi.getId(), omiDto.id());
    assertEquals(customisation, omiDto.customisation());

  }

  @Test
  void getCustomisationTest() throws Exception {

    Map<String, String> params = new HashMap<>();

    MvcResult action = mockMvc
        .perform(MockMvcRequestBuilders
            .get("/order-menu-item/" + storedOmis.getFirst().getId() + "/customisation")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(params)).accept(MediaType.APPLICATION_JSON))
        .andReturn();

    String customisation = action.getResponse().getContentAsString();
    assertEquals(storedOmis.getFirst().getCustomisation(), customisation);

  }

}
