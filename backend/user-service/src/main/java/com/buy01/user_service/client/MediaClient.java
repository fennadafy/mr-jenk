package com.buy01.user_service.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.MediaType;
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

    public MediaClient(@LoadBalanced RestClient.Builder builder,
            @Value("${app.media.base-url}") String baseUrl, // Which service?
            @Value("${app.media.upload-path}") String uploadPath) { // Which endpoint inside that service?
        this.restClient = builder.baseUrl(baseUrl).build(); // client with this base URL
        this.uploadPath = uploadPath;
    }

    // Receive an image from User Service, send it to Media Service as a multipart HTTP request forward the user's JWT, and return the URL of the uploaded image
    public String upload(byte[] bytes, String contentType, String token) {
        MultipartBodyBuilder body = new MultipartBodyBuilder(); // build the multipart body (Here, body is an object that you're using to prepare the content you want to send)
        body.part("file", new ByteArrayResource(bytes) { // wraps your byte array in a Spring Resource object
            @Override
            public String getFilename() {
                return "avatar";
            }
        }).contentType(MediaType.parseMediaType(contentType));

        MediaResponse response;
        try {
            response = restClient.post()
                    .uri(uploadPath)
                    .headers(h -> h.setBearerAuth(token))
                    .contentType(MediaType.MULTIPART_FORM_DATA)
                    .body(body.build()) // build multipart data that I have prepared
                    .retrieve() // retrieves the response
                    .body(MediaResponse.class);

        } catch (RestClientResponseException e) { // media answered with an error status
            int status = e.getStatusCode().value();
            if (status == 400) {
                throw new InvalidAvatarException(
                        "Invalid image. Please check that the file is a valid image.");
            }

            if (status == 413) {
                throw new InvalidAvatarException(
                        "Image is too large. Maximum allowed size is 2 MB.");
            }

            if (status == 415) {
                throw new InvalidAvatarException(
                        "Unsupported image type. Allowed types: JPEG, PNG, GIF, WebP, BMP.");
            }
            throw new MediaServiceException("The image service failed");

        } catch (RestClientException e) {
            // Connection or communication failure
            System.err.println("Media Service connection/client error:");
            e.printStackTrace();

            throw new MediaServiceException("The image service is unavailable");

        } catch (IllegalStateException e) {
            e.printStackTrace();

            throw new MediaServiceException("The image service returned an invalid response");
        }

        if (response == null || response.data() == null || response.data().url() == null
                || response.data().url().isBlank()) {
            throw new MediaServiceException("The image service returned an invalid response");
        }

        return response.data().url();
    }
}
