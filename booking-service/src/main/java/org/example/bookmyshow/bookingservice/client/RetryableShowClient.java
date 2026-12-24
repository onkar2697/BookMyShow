package org.example.bookmyshow.bookingservice.client;


import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import org.example.bookmyshow.bookingservice.dto.ShowResponse;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RetryableShowClient {

    private final ShowClient showClient;

    @Retry(name = "showServiceRetry")
    public ShowResponse getShowById(Long id) {
        return showClient.getShowById(id);
    }
}