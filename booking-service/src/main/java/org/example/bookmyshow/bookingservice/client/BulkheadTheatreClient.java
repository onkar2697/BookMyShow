package org.example.bookmyshow.bookingservice.client;


import io.github.resilience4j.bulkhead.annotation.Bulkhead;
import lombok.RequiredArgsConstructor;
import org.example.bookmyshow.bookingservice.dto.TheatreSeatPageResponse;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class BulkheadTheatreClient {

    private final RetryableTheatreClient retryableTheatreClient;

    @Bulkhead(name = "theatreServiceBulkhead")
    public TheatreSeatPageResponse getSeatsByScreenId(
            Long screenId, int page, int size) {

        return retryableTheatreClient.getSeatsByScreenId(screenId, page, size);
    }
}