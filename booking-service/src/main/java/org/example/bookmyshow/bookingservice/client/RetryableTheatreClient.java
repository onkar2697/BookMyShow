package org.example.bookmyshow.bookingservice.client;


import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import org.example.bookmyshow.bookingservice.dto.TheatreSeatPageResponse;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RetryableTheatreClient {

    private final TheatreClient theatreClient;

    @Retry(name = "theatreServiceRetry")
    public TheatreSeatPageResponse getSeatsByScreenId(
            Long screenId, int page, int size) {

        return theatreClient.getSeatsByScreenId(screenId, page, size);
    }
}