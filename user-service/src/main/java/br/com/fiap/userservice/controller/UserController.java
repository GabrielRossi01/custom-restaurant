package br.com.fiap.userservice.controller;

import br.com.fiap.userservice.model.User;
import br.com.fiap.userservice.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping
    public List<User> getAll() {
        return userService.findAll();
    }

    @GetMapping("{id}")
    public ResponseEntity<User> getById(@PathVariable Long id) {
        return ResponseEntity.ok(userService.findById(id));
    }

    @GetMapping("email/{email}")
    public ResponseEntity<User> getByEmail(@PathVariable String email) {
        return ResponseEntity.ok(userService.findByEmail(email));
    }

    @PostMapping
    public ResponseEntity<User> create(@Valid @RequestBody User user) {
        return ResponseEntity.ok(userService.save(user));
    }

    @PutMapping("{id}")
    public ResponseEntity<User> update(@PathVariable Long id, @Valid @RequestBody User body) {
        User user = userService.findById(id);
        user.setName(body.getName());
        user.setEmail(body.getEmail());
        user.setPreferredCuisine(body.getPreferredCuisine());
        user.setPricePreference(body.getPricePreference());
        user.setPreferredLocation(body.getPreferredLocation());
        return ResponseEntity.ok(userService.save(user));
    }

    @PatchMapping("{id}/preferences")
    public ResponseEntity<User> updatePreferences(
            @PathVariable Long id,
            @RequestParam(required = false) String cuisine,
            @RequestParam(required = false) String price,
            @RequestParam(required = false) String location) {
        return ResponseEntity.ok(userService.updatePreferences(id, cuisine, price, location));
    }

    @DeleteMapping("{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        userService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
