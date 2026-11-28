package com.buy01.user_service.client;

import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.MediaType;
import org.slf4j.Logger;
import org.springframework.http.client.MultipartBodyBuilder;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import com.buy01.user_service.dto.MediaResponse;
import com.buy01.user_service.exception.InvalidAvatarException;
import com.buy01.user_service.exception.MediaServiceException;

@Component
// purpose is to prepare an HTTP client that User Service will use to communicate with Media Service
public class MediaClient {

    // This is the HTTP client responsible for sending requests to Media Service
    private final RestClient restClient;
    private final String uploadPath;
    private static final Logger log = LoggerFactory.getLogger(MediaClient.class);


    public MediaClient(@LoadBalanced RestClient.Builder builder,
            // 	Which service?
            @Value("${app.media.base-url}") String baseUrl,
            //   Which endpoint inside that service?
            @Value("${app.media.upload-path}") String uploadPath) {
        this.restClient = builder.baseUrl(baseUrl).build();
        this.uploadPath = uploadPath;
    }
// Receive an image from User Service, send it to Media Service as a multipart HTTP request,
// forward the user's JWT, and return the URL of the uploaded image.

    public String upload(byte[] bytes, String contentType, String token) {

        // 1. build the multipart body (Here, body is an object that you're using to prepare the content you want to send)
        // MultipartBodyBuilder: It is a Spring helper that prepares the body of an HTTP multipart request
        MultipartBodyBuilder body = new MultipartBodyBuilder();
        // ByteArrayResource wraps your byte array in a Spring Resource object
        // Because Spring's HTTP message converters know how to read a Resource and write its contents into the HTTP request (Spring writes the bytes into the multipart request)
        body.part("file", new ByteArrayResource(bytes) {
            @Override
            public String getFilename() {
                return "avatar";
            }   // a fixed name: never trust the client's file name
        });

        // send it, with the same token
        MediaResponse response;
        try {
            response = restClient.post()
                    .uri(uploadPath)
                    .headers(h -> h.setBearerAuth(token))
                    .contentType(MediaType.MULTIPART_FORM_DATA)
                    // body.build()  -> Give me the finished multipart data that I have prepared ( body is still the builder. just We are using it to prepare the multipart data.)
                    // .body -> Put this data inside the body of my outgoing HTTP request.(Take the multipart data I prepared and attach it as the body of my POST request.)
                    .body(body.build())
                    // This executes the HTTP request and retrieves the response
                    .retrieve()
                    .body(MediaResponse.class);

        } catch (RestClientResponseException e) {
            int status = e.getStatusCode().value();
            log.warn("media-service answered {} to the avatar upload", status);
            if (status == 400 || status == 413 || status == 415 || status == 422) {
                throw new InvalidAvatarException("The image was rejected: use a JPEG, PNG, GIF, WebP or BMP image of at most 2 MB");
            }
            throw new MediaServiceException("The image service failed");
        } catch (RestClientException | IllegalStateException e) {       // down, timeout, TLS, no instance, bad body
            log.warn("media-service call failed: {}", e.toString());
            throw new MediaServiceException("The image service is unavailable");
        }

        // read the url
        if (response == null || response.data() == null || response.data().url() == null || response.data().url().isBlank()) {
            throw new MediaServiceException("The image service returned an invalid response");
        }

        return response.data().url();
    }
}
