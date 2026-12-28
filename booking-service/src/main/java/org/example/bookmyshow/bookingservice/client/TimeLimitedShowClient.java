package org.example.bookmyshow.bookingservice.client;


import io.github.resilience4j.timelimiter.annotation.TimeLimiter;
import lombok.RequiredArgsConstructor;
import org.example.bookmyshow.bookingservice.dto.ShowResponse;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;

@Component
@RequiredArgsConstructor
public class TimeLimitedShowClient {

    private final RetryableShowClient retryableShowClient;

    @TimeLimiter(name = "showServiceTimeLimiter")
    public CompletableFuture<ShowResponse> getShowById(Long id) {

        return CompletableFuture.supplyAsync(
                () -> retryableShowClient.getShowById(id)
        );
    }
}