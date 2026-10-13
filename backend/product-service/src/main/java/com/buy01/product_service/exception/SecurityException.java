package com.buy01.product_service.exception;

import java.io.IOException;
import java.util.Map;

import org.springframework.security.core.AuthenticationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

import com.fasterxml.jackson.databind.ObjectMapper;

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
                        AccessDeniedException accessDeniedException) throws IOException {

                String errMessg = "Access to this resource is denied";

                if ("POST".equalsIgnoreCase(request.getMethod()) &&
                                request.getRequestURI().equals("/api/miapp/products/create")) {
                        errMessg = "ONly sellers can create products. Please register as a seller";
                }

                writeError(response,
                                HttpStatus.FORBIDDEN,
                                errMessg,
                                request.getRequestURI());
        }

        private void writeError(HttpServletResponse response, HttpStatus status,
                        String message, String path) throws IOException {
                response.setStatus(status.value());
                response.setContentType("application/json");
                response.setCharacterEncoding("UTF-8");

                Map<String, Object> body = Map.of(
                                "errMessage", message,
                                "status", status.value(),
                                "error", status.getReasonPhrase(),
                                "path", path);

                objectMapper.writeValue(response.getOutputStream(), body);
        }
}