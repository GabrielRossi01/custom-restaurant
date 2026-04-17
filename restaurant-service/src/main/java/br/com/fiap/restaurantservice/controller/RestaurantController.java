package br.com.fiap.restaurantservice.controller;

import br.com.fiap.restaurantservice.model.Restaurant;
import br.com.fiap.restaurantservice.service.RestaurantService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("restaurants")
@RequiredArgsConstructor
public class RestaurantController {

    private final RestaurantService service;

    @GetMapping
    public List<Restaurant> getAll(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) Double minRating) {

        if (category != null && location != null) return service.findByCategoryAndLocation(category, location);
        if (category != null) return service.findByCategory(category);
        if (location != null) return service.findByLocation(location);
        if (minRating != null) return service.findByMinRating(minRating);
        return service.findAll();
    }

    @GetMapping("{id}")
    public ResponseEntity<Restaurant> getById(@PathVariable Long id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @PostMapping
    public ResponseEntity<Restaurant> create(@Valid @RequestBody Restaurant restaurant) {
        return ResponseEntity.ok(service.save(restaurant));
    }

    @PutMapping("{id}")
    public ResponseEntity<Restaurant> update(@PathVariable Long id, @RequestBody Restaurant body) {
        Restaurant r = service.findById(id);
        r.setName(body.getName());
        r.setCategory(body.getCategory());
        r.setLocation(body.getLocation());
        r.setRating(body.getRating());
        r.setPriceRange(body.getPriceRange());
        r.setDescription(body.getDescription());
        return ResponseEntity.ok(service.save(r));
    }

    @DeleteMapping("{id}")
    public ResponseEntity<Void> deleteById(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
