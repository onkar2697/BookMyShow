package org.example.bookmyshow.bookingservice.client;


import io.github.resilience4j.timelimiter.annotation.TimeLimiter;
import lombok.RequiredArgsConstructor;
import org.example.bookmyshow.bookingservice.dto.UserResponse;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;

@Component
@RequiredArgsConstructor
public class TimeLimitedUserClient {

    private final RateLimitedUserClient rateLimitedUserClient;

    @TimeLimiter(name = "userServiceTimeLimiter")
    public CompletableFuture<UserResponse> getUserById(Long id) {
        return CompletableFuture.supplyAsync(
                () -> rateLimitedUserClient.getUserById(id)
        );
    }
}