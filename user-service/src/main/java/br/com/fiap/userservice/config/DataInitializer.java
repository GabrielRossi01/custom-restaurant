package br.com.fiap.userservice.config;

import br.com.fiap.userservice.model.User;
import br.com.fiap.userservice.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
public class DataInitializer {

    @Bean
    CommandLineRunner loadUsers(UserRepository repository) {
        return args -> {
            if (repository.count() == 0) {
                repository.save(User.builder().name("Gabriel").email("gabriel@gmail.com").preferredCuisine("JAPANESE").pricePreference("HIGH").preferredLocation("Sao Paulo").build());
                repository.save(User.builder().name("Mariana").email("mariana@gmail.com").preferredCuisine("VEGAN").pricePreference("MEDIUM").preferredLocation("Campinas").build());
                repository.save(User.builder().name("Carlos").email("carlos@gmail.com").preferredCuisine("ITALIAN").pricePreference("MEDIUM").preferredLocation("Sao Paulo").build());
                repository.save(User.builder().name("Fernanda").email("fernanda@gmail.com").preferredCuisine("THAI").pricePreference("LOW").preferredLocation("Santo Andre").build());
            }
        };
    }
}
