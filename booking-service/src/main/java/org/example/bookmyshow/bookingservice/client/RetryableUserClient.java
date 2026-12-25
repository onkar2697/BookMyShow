package org.example.bookmyshow.bookingservice.client;

import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import org.example.bookmyshow.bookingservice.dto.UserResponse;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RetryableUserClient {

    private final UserClient userClient;

    @Retry(name = "userServiceRetry")
    public UserResponse getUserById(Long id) {
        return userClient.getUserById(id);
    }
}