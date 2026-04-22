package br.com.fiap.recommendationservice.service;
 
import br.com.fiap.recommendationservice.client.RestaurantClient;
import br.com.fiap.recommendationservice.client.UserClient;
import br.com.fiap.recommendationservice.dto.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.resilience.annotation.Retryable;
import org.springframework.stereotype.Service;
 
import java.util.List;
import java.util.stream.Collectors;
 
@Service
@Slf4j
public class RecommendationService {
 
    private final RestaurantClient restaurantClient;
    private final UserClient       userClient;
    private final ChatClient       chatClient;
 
    public RecommendationService(RestaurantClient restaurantClient,
                                 UserClient userClient,
                                 ChatClient.Builder chatClientBuilder) {
        this.restaurantClient = restaurantClient;
        this.userClient       = userClient;
        this.chatClient       = chatClientBuilder.build();
    }
 
    @Retryable(
        includes   = {Exception.class},
        maxRetries = 3,
        delay      = 1000,
        multiplier = 2.0,
        maxDelay   = 10000
    )
    public RecommendationResponse recommend(Long userId) {
        log.info("Gerando recomendação para userId: {}", userId);
 
        UserDTO user = userClient.findById(userId);
 
        List<RestaurantDTO> restaurants = restaurantClient.findByFilters(
                user.preferredCuisine(), 
                user.preferredLocation()  
        );
 
        if (restaurants == null || restaurants.isEmpty()) {
            log.warn("Nenhum restaurante encontrado com filtros, buscando todos.");
            restaurants = restaurantClient.findAll();
        }
 
        String aiSuggestion = generateAiSuggestion(user, restaurants);
 
        return new RecommendationResponse(  
                user.id(),
                user.name(),
                restaurants,
                aiSuggestion
        );
    }
 
    public String generateAiSuggestion(UserDTO user, List<RestaurantDTO> restaurants) {
        String lista = restaurants.stream()
                .map((RestaurantDTO r) -> String.format( 
                        "- %s | Categoria: %s | Local: %s | Avaliação: %.1f | Preço: %s",
                        r.name(), r.category(), r.location(),
                        r.rating() != null ? r.rating() : 0.0,
                        r.priceRange()))
                .collect(Collectors.joining(System.lineSeparator()));
 
        String prompt = String.format(
            "Você é um especialista em gastronomia brasileira.%n"
          + "Perfil: %s prefere culinária %s, faixa de preço %s, mora em %s.%n%n"
          + "Com base nos restaurantes abaixo, faça uma recomendação personalizada "
          + "explicando brevemente por que cada opção combina com este perfil. Máximo 3 parágrafos.%n%n"
          + "Restaurantes disponíveis:%n%s",
            user.name(), user.preferredCuisine(),
            user.pricePreference(), user.preferredLocation(), lista
        );
 
        log.info("Enviando prompt ao Groq para usuário: {}", user.name());
 
        return chatClient.prompt()
                .user(prompt)
                .call()
                .content();
    }
 
    public String freeAiSuggestion(String context) {
        log.info("Sugestão livre com contexto: {}", context);
        return chatClient.prompt()
                .user("Você é especialista em gastronomia. Sugira restaurantes e explique: " + context)
                .call()
                .content();
    }
}