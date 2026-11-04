package com.buy01.api_gateway.exception;

import java.util.ArrayList;
import java.util.List;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
// import org.springframework.boot.webflux.error.ErrorWebExceptionHandler;
import org.springframework.boot.webflux.error.ErrorWebExceptionHandler;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.server.ServerWebExchange;

import com.buy01.api_gateway.dto.ApiError;

import reactor.core.publisher.Mono;


@Component
@Order(-2)   // before Spring Boot's default handler, which has order -1
public class GlobalErrorHandler implements ErrorWebExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalErrorHandler.class);

    @Override
    public Mono<Void> handle(ServerWebExchange exchange, Throwable ex) {
        if (exchange.getResponse().isCommitted()) {
            return Mono.error(ex);                       // too late to change the response
        }
        HttpStatus status = statusFor(ex);
        if (status.is5xxServerError()) {                 // one short line, never the full stack trace
            log.warn("Gateway error {} on {}: {}", status.value(),
                    exchange.getRequest().getPath().value(), rootCause(ex));
        }
        return ApiError.write(exchange, status, messageFor(status));
    }

    private static HttpStatus statusFor(Throwable ex) {
        List<Throwable> chain = causeChain(ex);

        // timeouts first: ConnectTimeoutException is a ConnectException, so order matters
        if (chain.stream().anyMatch(t -> t instanceof io.netty.handler.timeout.TimeoutException
                || t instanceof java.util.concurrent.TimeoutException
                || t instanceof java.net.SocketTimeoutException
                || t instanceof io.netty.channel.ConnectTimeoutException)) {
            return HttpStatus.GATEWAY_TIMEOUT;                    // 504
        }
        if (chain.stream().anyMatch(t -> t instanceof java.net.ConnectException
                || t instanceof java.net.UnknownHostException
                || t instanceof java.nio.channels.UnresolvedAddressException)) {
            return HttpStatus.SERVICE_UNAVAILABLE;                // 503: nothing listens there
        }
        if (chain.stream().anyMatch(t -> t instanceof javax.net.ssl.SSLException
                || t instanceof reactor.netty.http.client.PrematureCloseException)) {
            return HttpStatus.BAD_GATEWAY;                        // 502: broken TLS or a bad answer
        }
        if (ex instanceof ResponseStatusException rse) {          // 404 for no route, 503 from lb://, ...
            HttpStatus resolved = HttpStatus.resolve(rse.getStatusCode().value());
            if (resolved != null) {
                return resolved;
            }
        }
        return HttpStatus.INTERNAL_SERVER_ERROR;
    }

    private static List<Throwable> causeChain(Throwable ex) {
        List<Throwable> chain = new ArrayList<>();
        for (Throwable t = ex; t != null && chain.size() < 10 && !chain.contains(t); t = t.getCause()) {
            chain.add(t);
        }
        return chain;
    }

    private static String rootCause(Throwable ex) {
        List<Throwable> chain = causeChain(ex);
        return chain.get(chain.size() - 1).toString();
    }

    private static String messageFor(HttpStatus status) {
        return switch (status) {
            case SERVICE_UNAVAILABLE -> "Service temporarily unavailable";
            case GATEWAY_TIMEOUT -> "The service took too long to respond";
            case BAD_GATEWAY -> "Invalid response from the service";
            case NOT_FOUND -> "Resource not found";
            default -> status.is5xxServerError() ? "Unexpected error" : status.getReasonPhrase();
        };
    }
}