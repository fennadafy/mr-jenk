package com.buy01.media_service.config;

import java.net.URI;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3Configuration;

@Configuration
public class RustFsConfig {
        // the S3 Configuration Bean
        // creates the S3Client used to communicate with RustFS
        @Bean
        public S3Client s3Client(
                        @Value("${rustfs.endpoint}") String endpoint,
                        @Value("${rustfs.access-key}") String accessKey,
                        @Value("${rustfs.secret-key}") String secretKey,
                        @Value("${rustfs.region}") String region) {

                return S3Client.builder()
                                .endpointOverride(URI.create(endpoint))
                                .region(Region.of(region))
                                .credentialsProvider(
                                                StaticCredentialsProvider.create(
                                                                AwsBasicCredentials.create(accessKey, secretKey)))
                                .serviceConfiguration(
                                                S3Configuration.builder()
                                                                .pathStyleAccessEnabled(true)
                                                                .build())
                                .build();
        }
}