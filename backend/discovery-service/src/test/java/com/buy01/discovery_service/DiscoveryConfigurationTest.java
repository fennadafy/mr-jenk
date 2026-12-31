package com.buy01.discovery_service;

import org.junit.jupiter.api.Test;
import org.springframework.core.io.support.ResourcePropertySource;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DiscoveryConfigurationTest {
    // Read the shipped defaults directly so the test profile cannot hide a deployment change.
    private final ResourcePropertySource defaults;

    // Load the same properties that Spring packages in the executable JAR.
    DiscoveryConfigurationTest() throws IOException {
        defaults = new ResourcePropertySource("classpath:application.properties");
    }

    // The application name should match the discovery service in Docker Compose.
    @Test
    void usesDiscoveryServiceName() {
        assertEquals("discovery-service", defaults.getProperty("spring.application.name"));
    }

    // All four clients use port 8761 in their Eureka URLs.
    @Test
    void listensOnClientConfiguredPort() {
        assertEquals("8761", defaults.getProperty("server.port"));
    }

    // A standalone Eureka server should not register itself as a client.
    @Test
    void disablesSelfRegistration() {
        assertEquals("false", defaults.getProperty("eureka.client.register-with-eureka"));
    }

    // The standalone server should not poll another registry during startup.
    @Test
    void disablesRegistryFetching() {
        assertEquals("false", defaults.getProperty("eureka.client.fetch-registry"));
    }
}
