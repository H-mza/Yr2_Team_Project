package com.teamproject8.backend.service;

import com.teamproject8.backend.dto.AllergenDto;
import com.teamproject8.backend.dto.MenuItemDto;
import com.teamproject8.backend.mapper.AllergenMapper;
import com.teamproject8.backend.mapper.DietaryRestrictionMapper;
import com.teamproject8.backend.mapper.MenuCategoryMapper;
import com.teamproject8.backend.mapper.MenuItemMapper;
import com.teamproject8.backend.models.Allergen;
import com.teamproject8.backend.models.DietaryRestriction;
import com.teamproject8.backend.models.MenuCategory;
import com.teamproject8.backend.models.MenuItem;
import com.teamproject8.backend.repository.AllergenRepository;
import com.teamproject8.backend.repository.DietaryRestrictionRepository;
import com.teamproject8.backend.repository.MenuCategoryRepository;
import com.teamproject8.backend.repository.MenuItemRepository;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for AllergenService.
 */
@SpringBootTest()
@AutoConfigureMockMvc()
@Transactional
@ActiveProfiles("test")
public class AllergenServiceTest {

  @Autowired
  private AllergenRepository allergenRepository;
  @Autowired
  private AllergenService allergenService;

  private final AllergenMapper menuItemMapper = new AllergenMapper();

  private final List<Allergen> allergens = new ArrayList<>();

  @BeforeEach
  public void beforeEach() {
    allergens.clear();
    for (int i = 0; i < 10; i++) {
      Allergen allergen = new Allergen();
      allergen.setName("Allergen #" + i);
      allergens.add(allergen);
    }
  }

  @Test
  public void testAdd() {
    Allergen allergen = allergens.getFirst();
    Allergen added = allergenService.add(allergen);

    assertEquals(allergen.getName(), added.getName());
    Allergen saved = allergenRepository.findByName(added.getName()).get();
    assertNotNull(saved);
    assertEquals(allergen.getName(), saved.getName());
  }

  @Test
  public void testGetAll() {
    insertAllergens();

    List<Allergen> getAll = allergenService.getAll();

    assertEquals(allergens.size(), getAll.size());

    for (int i = 0; i < allergens.size(); i++) {
      assertEquals(allergens.get(i).getName(), getAll.get(i).getName());
    }
  }

  @Test
  public void testGet() {
    insertAllergens();

    Allergen allergen = allergenRepository.findByName(
        allergens.getFirst().getName()).get();
    Allergen get = allergenService.get(allergen.getId());

    assertEquals(allergen.getName(), get.getName());
  }

  @Test
  public void testUpdate() {
    insertAllergens();

    Allergen allergen = allergenRepository.findByName(
        allergens.getFirst().getName()).get();

    AllergenDto allergenDto = new AllergenDto(
        null,
        "Updated name"
    );

    Allergen updated = allergenService.update(allergen.getId(), allergenDto);
    assertEquals(allergenDto.name(), updated.getName());
    Allergen saved = allergenRepository.findByName(updated.getName()).get();
    assertEquals(allergenDto.name(), saved.getName());
  }

  @Test
  public void testDelete() {
    insertAllergens();

    Allergen allergen = allergenRepository.findByName(
        allergens.getFirst().getName()).get();

    allergenService.delete(allergen.getId());

    assertTrue(allergenRepository.findById(allergen.getId()).isEmpty());
  }

  private void insertAllergens() {
    for (Allergen allergen : allergens) {
      allergenRepository.save(allergen);
    }
  }
}
