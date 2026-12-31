package org.example.bookmyshow.bookingservice.client;


import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import lombok.RequiredArgsConstructor;
import org.example.bookmyshow.bookingservice.dto.UserResponse;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RateLimitedUserClient {

    private final BulkheadUserClient bulkheadUserClient;

    @RateLimiter(name = "userServiceRateLimiter")
    public UserResponse getUserById(Long id) {
        return bulkheadUserClient.getUserById(id);
    }
}