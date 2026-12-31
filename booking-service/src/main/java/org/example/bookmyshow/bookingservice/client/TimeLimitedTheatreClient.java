package org.example.bookmyshow.bookingservice.client;


import io.github.resilience4j.timelimiter.annotation.TimeLimiter;
import lombok.RequiredArgsConstructor;
import org.example.bookmyshow.bookingservice.dto.TheatreSeatPageResponse;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;

@Component
@RequiredArgsConstructor
public class TimeLimitedTheatreClient {

    private final RateLimitedTheatreClient rateLimitedTheatreClient;

    @TimeLimiter(name = "theatreServiceTimeLimiter")
    public CompletableFuture<TheatreSeatPageResponse> getSeatsByScreenId(
            Long screenId, int page, int size) {

        return CompletableFuture.supplyAsync(
                () -> rateLimitedTheatreClient.getSeatsByScreenId(
                        screenId, page, size
                )
        );
    }
}