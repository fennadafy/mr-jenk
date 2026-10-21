package com.buy01.product_service.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.MultipartBodyBuilder;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.multipart.MultipartFile;

import com.buy01.product_service.dto.responseDTO.APIresponse;
import com.buy01.product_service.dto.responseDTO.MediaResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.client.RestClientResponseException;

@Component
public class MediaServiceClient {

    private final RestClient restClient;
    private static final Logger log = LoggerFactory.getLogger(MediaServiceClient.class);

    public MediaServiceClient(@Qualifier("loadBalancedRestClientBuilder") RestClient.Builder builder) {
        this.restClient = builder
                .baseUrl("https://media-service")
                .build();
    }

    public List<MediaResponse> uploadImages(List<MultipartFile> files, String productId, String authorization) {

        if (files == null || files.isEmpty()) {
            return List.of();
        }

        MultipartBodyBuilder bodyBuilder = new MultipartBodyBuilder();

        bodyBuilder.part("prID", productId);

        for (MultipartFile file : files) {
            bodyBuilder.part("files", file.getResource());
        }
        try {
            APIresponse<List<MediaResponse>> resp = restClient.post()
                    .uri("/api/media/images")
                    .header(HttpHeaders.AUTHORIZATION, authorization)
                    .contentType(MediaType.MULTIPART_FORM_DATA)
                    .body(bodyBuilder.build())
                    .retrieve()
                    .body(new ParameterizedTypeReference<APIresponse<List<MediaResponse>>>() {
                    });
            return resp != null && resp.data() != null ? resp.data() : List.of();
        } catch (RestClientResponseException ex) {
            log.error("========== MEDIA SERVICE ERROR ==========");
            log.error("HTTP Status: {}", ex.getStatusCode());
            log.error("Response Body: {}", ex.getResponseBodyAsString());
            log.error("=========================================");
            throw ex;
        } catch (ResourceAccessException ex) {
            log.error("Cannot connect to Media Service: {}", ex.getMessage(), ex);
            throw ex;
        }
    }
}
