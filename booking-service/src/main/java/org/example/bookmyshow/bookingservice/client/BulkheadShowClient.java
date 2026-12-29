package org.example.bookmyshow.bookingservice.client;


import io.github.resilience4j.bulkhead.annotation.Bulkhead;
import lombok.RequiredArgsConstructor;
import org.example.bookmyshow.bookingservice.dto.ShowResponse;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class BulkheadShowClient {

    private final RetryableShowClient retryableShowClient;

    @Bulkhead(name = "showServiceBulkhead")
    public ShowResponse getShowById(Long id) {
        return retryableShowClient.getShowById(id);
    }
}