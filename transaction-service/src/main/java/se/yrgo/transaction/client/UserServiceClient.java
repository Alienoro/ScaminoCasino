package se.yrgo.transaction.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import se.yrgo.transaction.exception.ResourceNotFoundException;

@Component
public class UserServiceClient {

    private final RestClient restClient;
    private final boolean validateUser;

    public UserServiceClient(
            @Value("${services.user.url}") String userServiceUrl,
            @Value("${services.user.validate:false}") boolean validateUser) {
        this.restClient = RestClient.builder()
                .baseUrl(userServiceUrl)
                .build();
        this.validateUser = validateUser;
    }

    public void verifyUserExists(Long userId) {
        if (!validateUser) {
            return;
        }
        try {
            restClient.get()
                    .uri("/{id}", userId)
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientException ex) {
            throw new ResourceNotFoundException("Användare med id " + userId + " hittades inte i user-service");
        }
    }
}