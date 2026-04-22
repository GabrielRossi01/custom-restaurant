package br.com.fiap.recommendationservice.client;
 
import br.com.fiap.recommendationservice.dto.UserDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.resilience.annotation.Retryable;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
 
@Component
@Slf4j
@RequiredArgsConstructor
public class UserClient {

    private static final String BASE_URL = "http://user-service/users";
 
    private final RestTemplate restTemplate;
 
    @Retryable(
        includes   = {Exception.class},
        maxRetries = 3,
        delay      = 1000,
        multiplier = 2.0,
        maxDelay   = 10000
    )
    public UserDTO findById(Long id) {
        log.info("Buscando usuário id: {} via LoadBalancer → user-service", id);
        return restTemplate.getForObject(BASE_URL + "/" + id, UserDTO.class);
    }
}