package br.com.fiap.recommendationservice.dto;

import java.time.LocalDateTime;
import java.util.List;

public record RecommendationEvent (
    Long userId,
    String userName,
    List<String> restaurantNames,
    LocalDateTime occurredAt
){}
