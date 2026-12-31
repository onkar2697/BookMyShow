package org.example.bookmyshow.bookingservice.client;


import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import lombok.RequiredArgsConstructor;
import org.example.bookmyshow.bookingservice.dto.TheatreSeatPageResponse;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RateLimitedTheatreClient {

    private final BulkheadTheatreClient bulkheadTheatreClient;

    @RateLimiter(name = "theatreServiceRateLimiter")
    public TheatreSeatPageResponse getSeatsByScreenId(
            Long screenId, int page, int size) {

        return bulkheadTheatreClient.getSeatsByScreenId(screenId, page, size);
    }
}