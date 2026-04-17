package br.com.fiap.restaurantservice.repository;

import br.com.fiap.restaurantservice.model.Restaurant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RestaurantRepository extends JpaRepository<Restaurant, Long> {
    List<Restaurant> findByCategory(String category);
    List<Restaurant> findByLocation(String location);
    List<Restaurant> findByRatingGreaterThanEqual(Double minRating);
    List<Restaurant> findByCategoryAndLocation(String category, String location);
}
