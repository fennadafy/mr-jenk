package com.buy01.media_service.service;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;

import com.buy01.media_service.exception.AppException;
import com.buy01.media_service.dto.responseDTO.PrREsponse;
import org.springframework.http.HttpStatus;

@Component
public class ProductServiceClient {

    private final RestClient restClient;

    public ProductServiceClient(@Qualifier("loadBalancedRestClientBuilder") RestClient.Builder builder) {

        this.restClient = builder
                .baseUrl("https://product-service")
                .build();
    }

    public PrREsponse getProductBYId(String prID) {
        try {
            return restClient.get()
                    .uri("/api/miapp/products/{prID}", prID)
                    .retrieve()
                    .body(PrREsponse.class);
        } catch (HttpClientErrorException.NotFound ex) {
            throw new AppException(
                    "Product not found with id: " + prID,
                    HttpStatus.NOT_FOUND);

        } catch (HttpClientErrorException ex) {
            System.err.println("Product-service HTTP status: " + ex.getStatusCode());
            System.err.println("Product-service response: " + ex.getResponseBodyAsString());

            throw new AppException(
                    "Product service rejected the request",
                    HttpStatus.valueOf(ex.getStatusCode().value()));

        } catch (ResourceAccessException ex) {
            System.err.println("PRODUCT SERVICE CONNECTION ERROR:");
            ex.printStackTrace();

            throw new AppException(
                    "Unable to communicate with product-service",
                    HttpStatus.SERVICE_UNAVAILABLE);

        } catch (IllegalStateException ex) {
            System.err.println("PRODUCT SERVICE DISCOVERY ERROR:");
            ex.printStackTrace();

            throw new AppException(
                    "No available product-service instance",
                    HttpStatus.SERVICE_UNAVAILABLE);
        }
    }

}