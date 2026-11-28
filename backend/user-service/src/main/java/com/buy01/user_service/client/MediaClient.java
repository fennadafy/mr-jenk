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
        }).contentType(MediaType.parseMediaType(contentType));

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

        } catch (RestClientResponseException e) {              // media answered with an error status
            int status = e.getStatusCode().value();
            if (status == 400) {
                throw new InvalidAvatarException(
                        "Invalid image. Please check that the file is a valid image."
                );
            }

            if (status == 413) {
                throw new InvalidAvatarException(
                        "Image is too large. Maximum allowed size is 2 MB."
                );
            }

            if (status == 415) {
                throw new InvalidAvatarException(
                        "Unsupported image type. Allowed types: JPEG, PNG, GIF, WebP, BMP."
                );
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

        // read the url
        if (response == null || response.data() == null || response.data().url() == null || response.data().url().isBlank()) {
            throw new MediaServiceException("The image service returned an invalid response");
        }

        return response.data().url();
    }
}
