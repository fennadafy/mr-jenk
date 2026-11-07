package com.buy01.media_service.exception;

import java.io.IOException;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class SecurityException implements AuthenticationEntryPoint, AccessDeniedHandler {

        private final ObjectMapper objectMapper;

        @Override
        public void commence(HttpServletRequest request, HttpServletResponse response,
                        AuthenticationException authException) throws IOException {
                writeError(response,
                                HttpStatus.UNAUTHORIZED,
                                "Invalid or missing authentication token",
                                request.getRequestURI());
        }

        @Override
        public void handle(HttpServletRequest request, HttpServletResponse response,
                        AccessDeniedException exception) throws IOException {

                writeError(response,
                                HttpStatus.FORBIDDEN,
                                "Access to this resource is denied",
                                request.getRequestURI());
        }

        private void writeError(HttpServletResponse response, HttpStatus status,
                        String message, String path) throws IOException {

                ErrorResponse error = new ErrorResponse(message, status,
                                status.getReasonPhrase(), path, null);

                response.setStatus(status.value());
                response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                objectMapper.writeValue(response.getOutputStream(), error);
        }
}