package com.buy01.product_service.service;

import java.util.List;
import java.util.Map;

import javax.print.attribute.standard.Media;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.client.MultipartBodyBuilder;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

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

    public List<MediaResponse> getImages(String prID) {
        System.out.println("=======================START GETTING IMAGES");
        try {
            System.out.println("=========================[1]");
            APIresponse<List<MediaResponse>> resp = restClient.get()
                    .uri("/api/media/images/{prID}", prID)
                    .retrieve()
                    .body(new ParameterizedTypeReference<APIresponse<List<MediaResponse>>>() {
                    });
            System.out.println("===========================RESP IMAGE =>" + resp.data());
            if (resp == null || resp.data() == null) {
                return List.of();
            }

            return resp.data();

        } catch (RestClientResponseException ex) {
            log.error("========== MEDIA SERVICE ERROR FOR GETTING IMAGES ==========");
            log.error("Response Body: {}", ex.getResponseBodyAsString());
            log.error("=========================================");
            throw ex;
        } catch (ResourceAccessException exp) {
            log.error("========== [2] MEDIA SERVICE ERROR FOR GETTING IMAGES ==========");

            log.error("Media Service I/O error", exp);

            Throwable cause = exp.getMostSpecificCause();
            log.error("Root cause: {}", cause.toString());
            throw exp;
        }
    }

    public Map<String, List<MediaResponse>> getImagesByIds(List<String> prIds) {
        System.out.println("=======================START GETTING IMAGES");
        if (prIds == null || prIds.isEmpty()) {
            return Map.of();
        }
        try {
            System.out.println("=========================[1]");
            APIresponse<Map<String, List<MediaResponse>>> resp = restClient.post()
                    .uri("/api/media/images/products")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(prIds)
                    .retrieve()
                    .body(new ParameterizedTypeReference<APIresponse<Map<String, List<MediaResponse>>>>() {
                    });
            System.out.println("===========================RESP IMAGE =>" + resp.data());
            if (resp == null || resp.data() == null) {
                return Map.of();
            }
            return resp.data();

        } catch (

        RestClientResponseException ex) {
            log.error("========== MEDIA SERVICE ERROR FOR GETTING IMAGES ==========");
            log.error("Response Body: {}", ex.getResponseBodyAsString());
            log.error("=========================================");
            throw ex;
        } catch (ResourceAccessException exp) {
            log.error("========== [2] MEDIA SERVICE ERROR FOR GETTING IMAGES ==========");

            log.error("Media Service I/O error", exp);

            Throwable cause = exp.getMostSpecificCause();
            log.error("Root cause: {}", cause.toString());
            throw exp;
        }
    }

    public void deleteImages(String prID, List<String> fileIds, String auth) {
        if (fileIds == null || fileIds.isEmpty()) {
            return;
        }

        try {
            restClient.method(HttpMethod.DELETE)
                    .uri("/api/media/images/products/{prID}", prID)
                    .header(HttpHeaders.AUTHORIZATION, auth)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(fileIds)
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientResponseException ex) {
            log.error("========== MEDIA SERVICE ERROR FOR DELETING IMAGES ==========");
            log.error("HTTP Status: {}", ex.getStatusCode());
            log.error("Response Body: {}", ex.getResponseBodyAsString());
            log.error("=============================================================");
            throw ex;

        } catch (ResourceAccessException ex) {
            log.error("Cannot connect to Media Service while deleting images: {}", ex.getMessage(), ex);
            throw ex;
        }
    }

}
