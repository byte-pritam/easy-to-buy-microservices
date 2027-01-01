package com.easytobuy.order.interceptor;

import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.http.HttpRequest;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

@Component
@Slf4j
public class CorrelationIdInterceptor implements ClientHttpRequestInterceptor {

    private static final String CORRELATION_HEADER = "X-Correlation-ID";

    private static final String MDC_KEY ="correlationId";

    @Override
    public ClientHttpResponse intercept(HttpRequest request, byte[] body,
                                        ClientHttpRequestExecution execution) throws IOException {
    // step 1 Reterieve correlationId from MDC
        String correlationId = MDC.get(MDC_KEY);

        // Step 2 add ID to ongoing request
        if(correlationId != null && !correlationId.isBlank()){
            request.getHeaders().set(CORRELATION_HEADER,correlationId);
        }
        long startTime = System.nanoTime();
        String status ="exception";

        try {
            log.info("Out going request method={} Path={}",request.getMethod(), request.getURI().getPath());

            // step 3 Execute actual HTTP request
            ClientHttpResponse response = execution.execute(request, body);
            status = String.valueOf(response.getStatusCode().value());

            //step4 Return response to Rest client
            return response;
        }finally {
            long duration = TimeUnit.NANOSECONDS.toMillis(
                    System.nanoTime() - startTime);

            log.info(
                    "Outgoing API completed path={} status={} durationMs={}",
                    request.getURI().getPath(),
                    status,
                    duration);
        }


    }
}













