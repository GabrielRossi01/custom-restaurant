package br.com.fiap.recommendationservice.dto;
 
public record UserDTO(
    Long id,
    String name,
    String email,
    String preferredCuisine,
    String pricePreference,
    String preferredLocation
) {}