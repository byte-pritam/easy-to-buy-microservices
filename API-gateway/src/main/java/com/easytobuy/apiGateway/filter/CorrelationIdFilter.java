package com.easytobuy.apiGateway.filter;

import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Component
@Slf4j
public class CorrelationIdFilter implements WebFilter {

    private static final String CORRELATION_HEADER =
            "X-Correlation-ID";

    private static final String MDC_KEY = "correlationId";

    @Override
    public Mono<Void> filter(
            ServerWebExchange exchange,
            WebFilterChain chain) {

        // Step 1: Get incoming request
        ServerHttpRequest request = exchange.getRequest();

        // Step 2: Process only business APIs
        if (!request.getPath().value().startsWith("/api/")) {
            return chain.filter(exchange);
        }

        // Step 3: Read existing correlation ID
        String existingId = request.getHeaders()
                .getFirst(CORRELATION_HEADER);

        // Step 4: Generate correlation ID if required
        String correlationId = getCorrelationId(existingId);

        // Step 5: Add correlation ID to downstream request
        ServerHttpRequest updatedRequest = request.mutate()
                .headers(headers ->
                        headers.set(CORRELATION_HEADER, correlationId))
                .build();

        // Step 6: Add correlation ID to response
        exchange.getResponse().beforeCommit(() -> {

            exchange.getResponse().getHeaders()
                    .set(CORRELATION_HEADER, correlationId);

            return Mono.empty();
        });

        // Step 7: Start measuring request duration
        long startTime = System.nanoTime();

        // Step 8: Log incoming request with MDC
        withCorrelationId(correlationId, () -> {

            log.info("Gateway request received method={} path={}",
                    request.getMethod(),
                    request.getPath());
        });

        // Step 9: Forward request to downstream service
        return chain.filter(
                exchange.mutate()
                        .request(updatedRequest)
                        .build()
        ).doFinally(signal -> {

            long duration = TimeUnit.NANOSECONDS.toMillis(
                    System.nanoTime() - startTime);

            // Step 10: Log completed request with MDC
            withCorrelationId(correlationId, () -> {

                log.info(
                        "Gateway request completed status={} durationMs={}",
                        exchange.getResponse().getStatusCode(),
                        duration);
            });
        });
    }

    private String getCorrelationId(String existingId) {

        if (existingId != null &&
                existingId.matches("[a-zA-Z0-9_-]{1,64}")) {

            return existingId;
        }

        return UUID.randomUUID().toString();
    }

    private void withCorrelationId(
            String correlationId,
            Runnable action) {

        String previousId = MDC.get(MDC_KEY);

        try {

            MDC.put(MDC_KEY, correlationId);

            action.run();

        } finally {

            if (previousId == null) {
                MDC.remove(MDC_KEY);
            } else {
                MDC.put(MDC_KEY, previousId);
            }
        }
    }
}