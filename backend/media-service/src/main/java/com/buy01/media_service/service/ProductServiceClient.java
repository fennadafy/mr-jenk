package com.buy01.media_service.service;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;

import com.buy01.media_service.exception.AppException;
import com.buy01.media_service.dto.responseDTO.APIResponse;
import com.buy01.media_service.dto.responseDTO.PrREsponse;
import org.springframework.http.HttpStatus;
import org.springframework.core.ParameterizedTypeReference;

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
            APIResponse<PrREsponse> resp = restClient.get()
                    .uri("/api/miapp/products/{prID}", prID)
                    .retrieve()
                    .body(new ParameterizedTypeReference<APIResponse<PrREsponse>>() {
                    });
            // System.out.println("----------------------------RESPONSE => " +
            // resp);
            if (resp == null || resp.data() == null) {
                throw new AppException("Product data is empty for id: " + prID, HttpStatus.BAD_GATEWAY);
            }
            return resp.data();

        } catch (HttpClientErrorException.NotFound ex) {
            throw new AppException("Product not found with id: " + prID, HttpStatus.NOT_FOUND);
        } catch (HttpClientErrorException ex) {
            // System.err.println("product service rsp: " + ex.getResponseBodyAsString());
            throw new AppException("Product service rejected the request",
                    HttpStatus.valueOf(ex.getStatusCode().value()));

        } catch (HttpServerErrorException ex) {
            throw new AppException("Product service encountered an error", HttpStatus.BAD_GATEWAY);
        } catch (ResourceAccessException ex) {
            throw new AppException("Unable to communicate with product service", HttpStatus.SERVICE_UNAVAILABLE);
        }
    }

}