package com.teamproject8.backend.dto;

public record MenuItemDTO (
    Long id,
    String name,
    String description,
    Double price,
    Long calories,
    Long stock,
    String imageUri
) {}