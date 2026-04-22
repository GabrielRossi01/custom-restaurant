package br.com.fiap.recommendationservice.controller;
 
import br.com.fiap.recommendationservice.dto.RecommendationResponse;
import br.com.fiap.recommendationservice.service.RecommendationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
 
@RestController
@RequestMapping("/recommendations")
@RequiredArgsConstructor
public class RecommendationController {
 
    private final RecommendationService service;

    @GetMapping("/user/{userId}")
    public ResponseEntity<RecommendationResponse> recommend(@PathVariable Long userId) {
        return ResponseEntity.ok(service.recommend(userId));
    }

    @PostMapping("/ai")
    public ResponseEntity<String> aiSuggestion(@RequestBody Map<String, String> body) {
        String context = body.getOrDefault("context", "");
        return ResponseEntity.ok(service.freeAiSuggestion(context));
    }
}