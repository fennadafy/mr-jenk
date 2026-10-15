package com.buy01.media_service.service;

import com.buy01.media_service.dto.responseDTO.UserREsponse;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;

import com.buy01.media_service.exception.AppException;
import org.springframework.http.HttpStatus;

@Component
public class UserServiceClient {

    private final RestClient restClient;

    public UserServiceClient(@Qualifier("loadBalancedRestClientBuilder") RestClient.Builder builder) {
        this.restClient = builder.baseUrl("http://user-service")
                .build();
    }

    public UserREsponse getUserById(String userId) {
        try {
            return restClient.get()
                    .uri("/api/users/{userID}", userId)
                    .retrieve()
                    .body(UserREsponse.class);
        } catch (HttpClientErrorException ex) {

            throw new AppException(
                    "User not found with id: " + userId,
                    // : "Access denied to user data",
                    HttpStatus.valueOf(ex.getStatusCode().value()));
        } catch (ResourceAccessException | IllegalStateException ex) {
            throw new AppException("USer service is unavailable. Please try again later",
                    HttpStatus.SERVICE_UNAVAILABLE);
        }
    }
}