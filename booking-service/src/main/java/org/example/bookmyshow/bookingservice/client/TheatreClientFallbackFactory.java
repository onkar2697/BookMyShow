package org.example.bookmyshow.bookingservice.client;


import org.example.bookmyshow.bookingservice.dto.TheatreSeatPageResponse;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;


//Circuit breaker configuration
@Component
public class TheatreClientFallbackFactory
        implements FallbackFactory<TheatreClient> {

    @Override
    public TheatreClient create(Throwable cause) {

        return new TheatreClient() {

            @Override
            public TheatreSeatPageResponse getSeatsByScreenId(
                    Long screenId, int page, int size) {

                throw new ResponseStatusException(
                        HttpStatus.SERVICE_UNAVAILABLE,
                        "Theatre Service is temporarily unavailable",
                        cause
                );
            }
        };
    }
}