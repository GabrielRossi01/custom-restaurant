package br.com.fiap.recommendationservice.client;
 
import br.com.fiap.recommendationservice.dto.RestaurantDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.resilience.annotation.Retryable;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;
import java.util.List;
 
@Component
@Slf4j
@RequiredArgsConstructor
public class RestaurantClient {
 
    private static final String BASE_URL = "http://restaurant-service/restaurants";
 
    private final RestTemplate restTemplate;
 
    @Retryable(
        includes   = {Exception.class},
        maxRetries = 3,
        delay      = 1000,
        multiplier = 2.0,
        maxDelay   = 10000
    )
    public List<RestaurantDTO> findAll() {
        log.info("Buscando todos os restaurantes via LoadBalancer → restaurant-service");
        ResponseEntity<List<RestaurantDTO>> resp = restTemplate.exchange(
                BASE_URL, HttpMethod.GET, null,
                new ParameterizedTypeReference<>() {});
        return resp.getBody();
    }
 
    @Retryable(
        includes   = {Exception.class},
        maxRetries = 3,
        delay      = 1000,
        multiplier = 2.0,
        maxDelay   = 10000
    )
    public List<RestaurantDTO> findByFilters(String category, String location) {
        UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(BASE_URL);
        if (category != null) builder.queryParam("category", category);
        if (location != null) builder.queryParam("location", location);
 
        log.info("Buscando restaurantes: category={}, location={}", category, location);
        ResponseEntity<List<RestaurantDTO>> resp = restTemplate.exchange(
                builder.toUriString(), HttpMethod.GET, null,
                new ParameterizedTypeReference<>() {});
        return resp.getBody();
    }
}