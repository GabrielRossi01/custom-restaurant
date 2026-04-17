package br.com.fiap.restaurantservice.service;

import br.com.fiap.restaurantservice.model.Restaurant;
import br.com.fiap.restaurantservice.repository.RestaurantRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.resilience.annotation.Retryable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class RestaurantService {

    private final RestaurantRepository repository;

    public List<Restaurant> findAll() {
        return repository.findAll();
    }

    public Restaurant findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Restaurant not found: " + id));
    }

    @Retryable(
            includes = {Exception.class},
            maxRetries = 3,
            delay = 1000,
            multiplier = 2.0,
            maxDelay = 8000
    )
    public List<Restaurant> findByCategory(String category) {
        log.info("Finding by category: {}", category);
        return repository.findByCategory(category);
    }

    @Retryable(
            includes  = {Exception.class},
            maxRetries = 3,
            delay = 1000,
            multiplier = 2.0,
            maxDelay = 8000
    )
    public List<Restaurant> findByLocation(String location) {
        log.info("Finding by location: {}", location);
        return repository.findByLocation(location);
    }

    public List<Restaurant> findByMinRating(Double minRating) {
        return repository.findByRatingGreaterThanEqual(minRating);
    }

    public List<Restaurant> findByCategoryAndLocation(String category, String location) {
        return repository.findByCategoryAndLocation(category, location);
    }

    public Restaurant save(Restaurant restaurant) {
        log.info("Saving restaurant: {}", restaurant.getName());
        return repository.save(restaurant);
    }

    public void delete(Long id) {
        log.info("Deleting restaurant with id: {}", id);
        repository.deleteById(id);
    }
}
