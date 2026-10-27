package com.buy01.media_service.service;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.buy01.media_service.exception.AppException;

import lombok.RequiredArgsConstructor;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.S3Exception;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import software.amazon.awssdk.core.exception.SdkClientException;
import software.amazon.awssdk.core.sync.RequestBody;

@Service
@RequiredArgsConstructor
public class ImageStorageSErvice {
    private final S3Client s3Client;

    @Value("${rustfs.bucket}")
    private String bucket;

    public String uploadIMage(MultipartFile file, String productId) {

        String objectKey = "products/" + productId + "/" + UUID.randomUUID();

        try {
            // construct Put Request targeting the RustFS instance
            PutObjectRequest request = PutObjectRequest.builder()
                    .bucket(bucket)
                    .key(objectKey)
                    .contentType(file.getContentType())
                    // immutable + 1 year => They never get reused for a different image. So caches can hold the response
                    // forever without ever revalidating
                    .cacheControl("public, max-age=31536000, immutable")// to serve image with proper caching headers
                    .build();

            // push data payload to RustFS cluster storage
            s3Client.putObject(
                    request,
                    RequestBody.fromInputStream(
                            file.getInputStream(),
                            file.getSize()));

            return objectKey;

        } catch (S3Exception e) {
            throw new AppException("unable to store the image", HttpStatus.BAD_GATEWAY);

        } catch (SdkClientException e) {
            throw new AppException(
                    "could not communicate with RustFS. Please try again later",
                    HttpStatus.SERVICE_UNAVAILABLE);
        } catch (IOException e) {
            throw new AppException("Unable to process the uploaded image", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    public void deleteImage(String imagePath) {
        try {
            DeleteObjectRequest request = DeleteObjectRequest.builder()
                    .bucket(bucket)
                    .key(imagePath)
                    .build();

            s3Client.deleteObject(request);
        } catch (S3Exception e) {
            throw new AppException("unable to delete the image from storage", HttpStatus.BAD_GATEWAY);
        } catch (SdkClientException e) {
            throw new AppException("Could not communicate with RustFS", HttpStatus.SERVICE_UNAVAILABLE);
        }
    }
}
