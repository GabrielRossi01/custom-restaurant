package br.com.fiap.userservice.service;

import br.com.fiap.userservice.model.User;
import br.com.fiap.userservice.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.resilience.annotation.Retryable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class UserService {

    private final UserRepository repository;

    public List<User> findAll() {
        return repository.findAll();
    }

    @Retryable(
            includes = {Exception.class},
            maxRetries = 3,
            delay = 1000,
            multiplier = 2.0,
            maxDelay = 8000
    )
    public User findById(Long id) {
        log.info("Finding user with id: {}", id);
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("User with id " + id + " not found"));
    }

    public User findByEmail(String email) {
        return repository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User with email " + email + " not found"));
    }

    public User save(User user) {
        log.info("Saving user: {}", user.getEmail());
        return repository.save(user);
    }

    public User updatePreferences(Long id, String cuisine, String price, String location) {
        var user = findById(id);
        if (cuisine != null) user.setPreferredCuisine(cuisine);
        if (price != null) user.setPricePreference(price);
        if (location != null) user.setPreferredLocation(location);
        log.info("Preferences up to date for user id : {}", id);
        return  repository.save(user);
    }

    public void delete(Long id) {
        log.info("Deleting user with id: {}", id);
        repository.deleteById(id);
    }
}
