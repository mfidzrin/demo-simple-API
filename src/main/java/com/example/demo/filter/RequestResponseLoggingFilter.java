package com.example.demo.filter;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;
import reactor.util.context.Context;

import java.util.UUID;

import static net.logstash.logback.argument.StructuredArguments.raw;

@Slf4j
@Component
public class RequestResponseLoggingFilter implements WebFilter, Ordered {

    private static final String REQUEST_ID_HEADER = "X-Request-ID";
    private static final String REQUEST_START_TIME = "REQUEST_START_TIME";
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        ServerHttpResponse response = exchange.getResponse();

        String requestId = getOrGenerateRequestId(request);
        long startTime = System.currentTimeMillis();

        // Add request ID to response headers
        response.getHeaders().add(REQUEST_ID_HEADER, requestId);

        // Create decorators to capture bodies
        LoggingServerHttpRequestDecorator requestDecorator = new LoggingServerHttpRequestDecorator(request);
        LoggingServerHttpResponseDecorator responseDecorator = new LoggingServerHttpResponseDecorator(response);
        
        // Create new exchange with decorators
        ServerWebExchange decoratedExchange = exchange.mutate()
                .request(requestDecorator)
                .response(responseDecorator)
                .build();

        // Store start time in exchange attributes
        decoratedExchange.getAttributes().put(REQUEST_START_TIME, startTime);

        return chain.filter(decoratedExchange)
                .contextWrite(Context.of("requestId", requestId))
                .doOnSubscribe(subscription -> {
                    // Log incoming request with body
                    logRequestWithBody(requestDecorator, requestId);
                })
                .doFinally(signalType -> {
                    // Log outgoing response with body
                    Long startTimeAttr = (Long) decoratedExchange.getAttributes().get(REQUEST_START_TIME);
                    long duration = startTimeAttr != null ? System.currentTimeMillis() - startTimeAttr : 0;
                    logResponseWithBody(responseDecorator, requestId, duration);
                });
    }

    private String getOrGenerateRequestId(ServerHttpRequest request) {
        String requestId = request.getHeaders().getFirst(REQUEST_ID_HEADER);
        if (requestId == null || requestId.trim().isEmpty()) {
            requestId = UUID.randomUUID().toString();
        }

        return requestId;
    }

    private void logRequestWithBody(LoggingServerHttpRequestDecorator request, String requestId) {
        try {
            MDC.put("requestId", requestId);
            MDC.put("operation", "REQUEST");
            
            String body = request.getCachedBody();
            String formattedBody = formatBody(body);

            log.info("Incoming request: {} {} from {} - Headers: {} - Query: {} - Request Body: {}",
                    request.getMethod(),
                    request.getPath().value(),
                    getClientIp(request),
                    sanitizeHeaders(request.getHeaders().toSingleValueMap().toString()),
                    request.getQueryParams(),
                    raw("requestBody", formattedBody)
            );
        } finally {
            MDC.remove("operation");
        }
    }

    private void logResponseWithBody(LoggingServerHttpResponseDecorator response, String requestId, long duration) {
        try {
            MDC.put("requestId", requestId);
            MDC.put("operation", "RESPONSE");
            MDC.put("duration", String.valueOf(duration));

            String body = response.getCachedBody();
            String formattedBody = formatBody(body);

            log.info("Outgoing response: {} - Duration: {}ms - Headers: {} Response Body: {}",
                    response.getStatusCode(),
                    duration,
                    sanitizeHeaders(response.getHeaders().toSingleValueMap().toString()),
                    raw("responseBody", formattedBody)
            );
        } finally {
            MDC.remove("operation");
            MDC.remove("duration");
        }
    }

    private String getClientIp(ServerHttpRequest request) {
        String xForwardedFor = request.getHeaders().getFirst("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }

        String xRealIp = request.getHeaders().getFirst("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty()) {
            return xRealIp;
        }

        return request.getRemoteAddress() != null ?
                request.getRemoteAddress().getAddress().getHostAddress() : "unknown";
    }

    private String sanitizeHeaders(String headers) {
        if (headers == null) return "{}";

        // Remove sensitive information from headers
        return headers
                .replaceAll("(?i)(authorization|cookie|x-api-key)=[^,}]*", "$1=***")
                .replaceAll("(?i)(password|token|secret)=[^,}]*", "$1=***");
    }
    
    private String formatBody(String body) {
        if (body == null || body.trim().isEmpty()) {
            return "[empty]";
        }
        
        try {
            JsonNode jsonNode = objectMapper.readTree(body);
            // Compact JSON without pretty printing
            return objectMapper.writeValueAsString(jsonNode);
        } catch (Exception e) {
            // If it's not valid JSON, return as-is with truncation
            return body.length() > 1000 ? body.substring(0, 1000) + "... [truncated]" : body;
        }
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE + 1;
    }
}