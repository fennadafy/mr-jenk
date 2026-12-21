package com.buy01.user_service.config;

import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Scope;
import org.springframework.web.client.RestClient;

@Configuration
// This class creates the RestClient.Builder(as a tool for preparing an HTTP client.) objects that Spring can inject.
public class MediaClientConfig {

    // Eureka uses this one
    @Bean
    @Primary
    @Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
    RestClient.Builder restClientBuilder() {
        return RestClient.builder();
    }

    // MediaClient uses this one
    @Bean
    // Creates and registers a RestClient.Builder in the Spring Container
    @LoadBalanced
    // Enables service discovery and client-side load balancing
    // when calling other services by their registered service names
    RestClient.Builder loadBalancedRestClientBuilder() {
        // Creates the builder that will be used to configure HTTP clients
        return RestClient.builder();
    }
}
