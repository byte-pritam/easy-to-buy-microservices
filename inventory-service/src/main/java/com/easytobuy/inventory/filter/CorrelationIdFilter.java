package com.easytobuy.inventory.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE+10)
@Slf4j
public class CorrelationIdFilter extends OncePerRequestFilter {

    private static final String CORRELATION_HEARDER= "X-Correlation-ID";
    private static final String MDC_KEY = "correlationId";

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) throws ServletException {
        return !request.getRequestURI()
                .startsWith("/api/");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {

        // Read correlation id from httpheader
        String correlationId = request.getHeader(CORRELATION_HEARDER);

        // Step 2: Generate ID for direct requests if required
        if (correlationId == null ||
                !correlationId.matches("[a-zA-Z0-9_-]{1,64}")) {

            correlationId = UUID.randomUUID().toString();
        }

        // Preserve any existing MDC value
        String previousId = MDC.get(MDC_KEY);

        // store ID in MDC
        MDC.put(MDC_KEY, correlationId);
        long startTime = System.nanoTime();
        boolean completed= false;
        try{
            log.info(
                    "Request received method={} path={}",
                    request.getMethod(),
                    request.getRequestURI());

            filterChain.doFilter(request,response);
            completed=true;
        }finally {
            long duration = TimeUnit.NANOSECONDS.toMillis(
                    System.nanoTime() - startTime);

            log.info(
                    "Request completed status={} durationMs={}",
                    completed ? response.getStatus() : "exception",
                    duration);

            // cleanup MDC
            if(previousId == null){
                MDC.remove(MDC_KEY);
            }else{
                MDC.put(MDC_KEY,previousId);
            }
        }
    }
}
