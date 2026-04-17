package br.com.fiap.restaurantservice.config;

import br.com.fiap.restaurantservice.model.Restaurant;
import br.com.fiap.restaurantservice.repository.RestaurantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
public class DataInitializer {

    @Bean
    CommandLineRunner loadRestaurants(RestaurantRepository repository) {
        return args -> {
            if (repository.count() == 0) {
                repository.save(Restaurant.builder().name("Sushi Hiroshi").category("JAPANESE").location("Sao Paulo").rating(4.8).priceRange("HIGH").description("Tradicional sushi bar").build());
                repository.save(Restaurant.builder().name("Cantina Bella").category("ITALIAN").location("Sao Paulo").rating(4.5).priceRange("MEDIUM").description("Massas artesanais").build());
                repository.save(Restaurant.builder().name("Churrascaria Sul").category("BRAZILIAN").location("Campinas").rating(4.6).priceRange("HIGH").description("Rodizio gaucho").build());
                repository.save(Restaurant.builder().name("Pad Thai Express").category("THAI").location("Sao Paulo").rating(4.3).priceRange("LOW").description("Culinaria tailandesa").build());
                repository.save(Restaurant.builder().name("Burger Artesanal").category("AMERICAN").location("Santo Andre").rating(4.2).priceRange("LOW").description("Hamburguers gourmet").build());
                repository.save(Restaurant.builder().name("La Brasserie").category("FRENCH").location("Sao Paulo").rating(4.7).priceRange("HIGH").description("Bistro frances").build());
                repository.save(Restaurant.builder().name("Emporio Vegano").category("VEGAN").location("Campinas").rating(4.4).priceRange("MEDIUM").description("Culinaria plant-based").build());
            }
        };
    }
}
