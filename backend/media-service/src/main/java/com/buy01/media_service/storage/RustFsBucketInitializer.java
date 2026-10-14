package com.buy01.media_service.storage;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.BucketAlreadyOwnedByYouException;
import software.amazon.awssdk.services.s3.model.CreateBucketRequest;
import software.amazon.awssdk.services.s3.model.HeadBucketRequest;

@Component
public class RustFsBucketInitializer implements ApplicationRunner {

    private final S3Client s3Client;
    private final String bucketName;

    // ensures the images bucket exists when the application starts
    public RustFsBucketInitializer(S3Client s3Client, @Value("${rustfs.bucket}") String bucketName) {
        this.s3Client = s3Client;
        this.bucketName = bucketName;
    }

    @Override
    public void run(ApplicationArguments args) {
        try {
            s3Client.headBucket(HeadBucketRequest.builder()
                    .bucket(bucketName)
                    .build());

            System.out.println("RustFS bucket already exists: " + bucketName);
        } catch (software.amazon.awssdk.services.s3.model.S3Exception exception) {
            if (exception.statusCode() != 404) {
                throw exception;
            }

            try {
                s3Client.createBucket(CreateBucketRequest.builder()
                        .bucket(bucketName)
                        .build());

                System.out.println("Created RustFS bucket: " + bucketName);
            } catch (BucketAlreadyOwnedByYouException ignored) {
                System.out.println("RustFS bucket already exists: " + bucketName);
            }
        }
    }
}