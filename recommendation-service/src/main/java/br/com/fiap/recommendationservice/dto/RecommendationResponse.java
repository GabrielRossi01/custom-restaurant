package br.com.fiap.recommendationservice.dto;
 
import java.util.List;
 
public record RecommendationResponse(
    Long userId,
    String userName,
    List<RestaurantDTO> restaurants,
    String aiSuggestion
) {}