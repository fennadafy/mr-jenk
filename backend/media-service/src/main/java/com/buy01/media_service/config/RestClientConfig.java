package com.buy01.media_service.config;

import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;
import org.springframework.context.annotation.Primary;

@Configuration
public class RestClientConfig {

    // used by clients that must connect directly to a URL.
    @Bean
    @Primary
    public RestClient.Builder restClientBuilder() {
        return RestClient.builder();
    }

    // used only for calls addressed by service name
    @Bean("loadBalancedRestClientBuilder")
    // tells Spring Cloud to resolve service names through its load-balancing
    // infrastructure
    @LoadBalanced
    public RestClient.Builder loadBalancedRestClientBuilder() {
        return RestClient.builder();
    }
}