package br.com.fiap.recommendationservice.dto;
 
public record RestaurantDTO(
    Long id,
    String name,
    String category,
    String location,
    Double rating,
    String priceRange,
    String description
) {}