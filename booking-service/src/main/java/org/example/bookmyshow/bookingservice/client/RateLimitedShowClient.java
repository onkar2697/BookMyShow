package org.example.bookmyshow.bookingservice.client;


import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import lombok.RequiredArgsConstructor;
import org.example.bookmyshow.bookingservice.dto.ShowResponse;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RateLimitedShowClient {

    private final BulkheadShowClient bulkheadShowClient;

    @RateLimiter(name = "showServiceRateLimiter")
    public ShowResponse getShowById(Long id) {
        return bulkheadShowClient.getShowById(id);
    }
}