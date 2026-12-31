package com.buy01.discovery_service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT)
@ActiveProfiles("test")
class DiscoveryServiceApplicationTests {
    // Spring reports the free port assigned to this test server.
    @LocalServerPort
    private int port;

    // Verify that the running application exposes the registry at the path used by clients.
    @Test
    void servesEurekaRegistry() throws Exception {
        var request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/eureka/apps"))
                .header("Accept", "application/json")
                .timeout(java.time.Duration.ofSeconds(10))
                .build();
        try (var client = HttpClient.newHttpClient()) {
            var response = client.send(request, HttpResponse.BodyHandlers.ofString());
            assertEquals(200, response.statusCode());
            assertTrue(response.body().contains("\"applications\""), response.body());
        }
    }
}
