package com.buy01.product_service.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import com.buy01.product_service.dto.responseDTO.OwnerData;
import com.buy01.product_service.exception.AppException;
import org.springframework.web.client.ResourceAccessException;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.beans.factory.annotation.Qualifier;

@Component
public class UserServiceClient {

    private final RestClient restClient;

    // public UserServiceClient(
    // RestClient.Builder builder,
    // @Value("${services.user.url}") String userServiceUrl) {

    // this.restClient = builder
    // .baseUrl(userServiceUrl)
    // .build();
    // }
    public UserServiceClient(@Qualifier("loadBalancedRestClientBuilder") RestClient.Builder builder,
            @Value("${services.user.url}") String userServiceUrl) {

        this.restClient = builder
                .baseUrl(userServiceUrl)
                .build();
    }

    public OwnerData getUserInfo(String userId) {
        try {

            // var authentication = SecurityContextHolder.getContext().getAuthentication();

            // if (!(authentication instanceof JwtAuthenticationToken jwtAuth)) {
            // throw new IllegalStateException(
            // "The current authentication is not a JWT authentication");
            // }

            // String token = jwtAuth.getToken().getTokenValue();

            return restClient.get()
                    // THIS BUILD the request to user-service
                    .uri("/api/users/{userID}", userId)
                    // .headers(headers -> headers.setBearerAuth(token))
                    .retrieve()
                    .body(OwnerData.class);
        } catch (HttpClientErrorException ex) {
            System.err.println("User-service status: " + ex.getStatusCode());
            System.err.println("User-service response: " + ex.getResponseBodyAsString());
            throw new AppException(
                    "User not found with id: " + userId,
                    // : "Access denied to user data",
                    HttpStatus.valueOf(ex.getStatusCode().value()));
        } catch (ResourceAccessException ex) {
            Throwable cause = ex.getMostSpecificCause();

            System.err.println("Failed to connect to User Service");
            System.err.println("Configured URL: " + restClient);
            System.err.println("Root cause type: " + cause.getClass().getName());
            System.err.println("Root cause message: " + cause.getMessage());

            throw new AppException(
                    "Failed to connect to User Service: " + cause.getMessage(),
                    HttpStatus.SERVICE_UNAVAILABLE);
        }
    }

    public List<OwnerData> getSellersInfo(List<String> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            return List.of();
        }

        try {
            List<OwnerData> sellers = restClient.post()
                    .uri("/api/users/public")
                    .body(userIds)
                    .retrieve()
                    .body(new org.springframework.core.ParameterizedTypeReference<List<OwnerData>>() {
                    });

            return sellers != null ? sellers : List.of();

        } catch (HttpClientErrorException ex) {
            throw new AppException(
                    "FAiled to retrieve sellers data from user service",
                    HttpStatus.valueOf(ex.getStatusCode().value()));
        }
    }
}