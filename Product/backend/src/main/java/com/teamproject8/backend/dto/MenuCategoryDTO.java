package com.teamproject8.backend.dto;

import java.util.List;

public record MenuCategoryDTO(
    Long id,
    String name,
    Long displayOrder
) {}