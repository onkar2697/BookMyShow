package org.example.bookmyshow.bookingservice.client;


import org.example.bookmyshow.bookingservice.dto.ShowResponse;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;


//Circuit breaker configuration
@Component
public class ShowClientFallbackFactory
        implements FallbackFactory<ShowClient> {

    @Override
    public ShowClient create(Throwable cause) {

        return new ShowClient() {

            @Override
            public ShowResponse getShowById(Long id) {

                throw new ResponseStatusException(
                        HttpStatus.SERVICE_UNAVAILABLE,
                        "Show Service is temporarily unavailable",
                        cause
                );
            }
        };
    }
}