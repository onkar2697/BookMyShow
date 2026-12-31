package org.example.bookmyshow.bookingservice.client;


import io.github.resilience4j.bulkhead.annotation.Bulkhead;
import lombok.RequiredArgsConstructor;
import org.example.bookmyshow.bookingservice.dto.UserResponse;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class BulkheadUserClient {

    private final RetryableUserClient retryableUserClient;

    @Bulkhead(name = "userServiceBulkhead")
    public UserResponse getUserById(Long id) {
        return retryableUserClient.getUserById(id);
    }
}