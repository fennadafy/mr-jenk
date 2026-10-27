package com.buy01.media_service.storage;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.BucketAlreadyOwnedByYouException;
import software.amazon.awssdk.services.s3.model.CreateBucketRequest;
import software.amazon.awssdk.services.s3.model.HeadBucketRequest;
import software.amazon.awssdk.services.s3.model.PutBucketPolicyRequest;
import software.amazon.awssdk.services.s3.model.S3Exception;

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
        ensureBucketExists();
        ensurePublicReadPolicy();
    }

    private void ensureBucketExists() {
        try {
            s3Client.headBucket(HeadBucketRequest.builder()
                    .bucket(bucketName)
                    .build());

            System.out.println("RustFS bucket already exists: " + bucketName);
        } catch (S3Exception exp) {
            if (exp.statusCode() != 404) {
                throw exp;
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

    private void ensurePublicReadPolicy() {
        String policy = """
                {
                  "Version": "2012-10-17",
                  "Statement": [{
                    "Sid": "PublicReadProductImages",
                    "Effect": "Allow",
                    "Principal": "*",
                    "Action": "s3:GetObject",
                    "Resource": "arn:aws:s3:::%s/products/*"
                  }]
                }
                """.formatted(bucketName);

        try {
            s3Client.putBucketPolicy(PutBucketPolicyRequest.builder()
                    .bucket(bucketName)
                    .policy(policy)
                    .build());
            System.out.println("Public-read policy applied to " + bucketName + "/products/*");
        } catch (S3Exception e) {
            System.err.println("Warning: could not apply bucket policy: " + e.getMessage());
        }
    }
}