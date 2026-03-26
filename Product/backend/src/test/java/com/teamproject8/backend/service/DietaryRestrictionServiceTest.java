package com.teamproject8.backend.service;

import com.teamproject8.backend.dto.DietaryRestrictionDto;
import com.teamproject8.backend.mapper.DietaryRestrictionMapper;
import com.teamproject8.backend.models.DietaryRestriction;
import com.teamproject8.backend.repository.DietaryRestrictionRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for DietaryRestrictionService.
 */
@SpringBootTest()
@AutoConfigureMockMvc()
@Transactional
@ActiveProfiles("test")
public class DietaryRestrictionServiceTest {

  @Autowired
  private DietaryRestrictionRepository dietaryRestrictionRepository;
  @Autowired
  private DietaryRestrictionService dietaryRestrictionService;

  private final DietaryRestrictionMapper menuItemMapper = new DietaryRestrictionMapper();

  private final List<DietaryRestriction> dietaryRestrictions = new ArrayList<>();

  @BeforeEach
  public void beforeEach() {
    dietaryRestrictions.clear();
    for (int i = 0; i < 10; i++) {
      DietaryRestriction dietaryRestriction = new DietaryRestriction();
      dietaryRestriction.setName("DietaryRestriction #" + i);
      dietaryRestrictions.add(dietaryRestriction);
    }
  }

  @Test
  public void testAdd() {
    DietaryRestriction dietaryRestriction = dietaryRestrictions.getFirst();
    DietaryRestriction added = dietaryRestrictionService.add(dietaryRestriction);

    assertEquals(dietaryRestriction.getName(), added.getName());
    DietaryRestriction saved = dietaryRestrictionRepository.findByName(added.getName()).get();
    assertNotNull(saved);
    assertEquals(dietaryRestriction.getName(), saved.getName());
  }

  @Test
  public void testGetAll() {
    insertDietaryRestrictions();

    List<DietaryRestriction> getAll = dietaryRestrictionService.getAll();

    assertEquals(dietaryRestrictions.size(), getAll.size());

    for (int i = 0; i < dietaryRestrictions.size(); i++) {
      assertEquals(dietaryRestrictions.get(i).getName(), getAll.get(i).getName());
    }
  }

  @Test
  public void testGet() {
    insertDietaryRestrictions();

    DietaryRestriction dietaryRestriction = dietaryRestrictionRepository.findByName(
        dietaryRestrictions.getFirst().getName()).get();
    DietaryRestriction get = dietaryRestrictionService.get(dietaryRestriction.getId());

    assertEquals(dietaryRestriction.getName(), get.getName());
  }

  @Test
  public void testUpdate() {
    insertDietaryRestrictions();

    DietaryRestriction dietaryRestriction = dietaryRestrictionRepository.findByName(
        dietaryRestrictions.getFirst().getName()).get();

    DietaryRestrictionDto dietaryRestrictionDto = new DietaryRestrictionDto(
        null,
        "Updated name"
    );

    DietaryRestriction updated = dietaryRestrictionService.update(dietaryRestriction.getId(), dietaryRestrictionDto);
    assertEquals(dietaryRestrictionDto.name(), updated.getName());
    DietaryRestriction saved = dietaryRestrictionRepository.findByName(updated.getName()).get();
    assertEquals(dietaryRestrictionDto.name(), saved.getName());
  }

  @Test
  public void testDelete() {
    insertDietaryRestrictions();

    DietaryRestriction dietaryRestriction = dietaryRestrictionRepository.findByName(
        dietaryRestrictions.getFirst().getName()).get();

    dietaryRestrictionService.delete(dietaryRestriction.getId());

    assertTrue(dietaryRestrictionRepository.findById(dietaryRestriction.getId()).isEmpty());
  }

  private void insertDietaryRestrictions() {
    for (DietaryRestriction dietaryRestriction : dietaryRestrictions) {
      dietaryRestrictionRepository.save(dietaryRestriction);
    }
  }
}
