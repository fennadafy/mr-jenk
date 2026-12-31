package com.buy01.user_service.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RestAuthenticationEntryPointTest {

    @Test
    void missingAuthenticationReturns401() throws IOException {
        assertUnauthorized(new InsufficientAuthenticationException("Missing credentials"),
                "Authentication required");
    }

    @Test
    void expiredTokenReturnsSpecificMessage() throws IOException {
        var error = new OAuth2Error("invalid_token", "JWT expired yesterday", null);
        assertUnauthorized(new OAuth2AuthenticationException(error), "Token expired");
    }

    @Test
    void invalidTokenReturnsGenericMessage() throws IOException {
        var error = new OAuth2Error("invalid_token", "Invalid signature", null);
        assertUnauthorized(new OAuth2AuthenticationException(error), "Invalid token");
    }

    private void assertUnauthorized(AuthenticationException exception, String expectedMessage) throws IOException {
        var request = new MockHttpServletRequest("GET", "/api/users/me");
        var response = new MockHttpServletResponse();

        new RestAuthenticationEntryPoint().commence(request, response, exception);

        assertEquals(401, response.getStatus());
        assertEquals("Bearer", response.getHeader(HttpHeaders.WWW_AUTHENTICATE));
        var contentType = MediaType.parseMediaType(response.getContentType());
        assertEquals(MediaType.APPLICATION_JSON_VALUE, contentType.getType() + "/" + contentType.getSubtype());
        assertEquals("UTF-8", response.getCharacterEncoding());

        var json = new ObjectMapper().readTree(response.getContentAsString());
        assertEquals(401, json.path("status").asInt());
        assertEquals("Unauthorized", json.path("error").asText());
        assertEquals(expectedMessage, json.path("message").asText());
        assertEquals(request.getRequestURI(), json.path("path").asText());
    }
}
