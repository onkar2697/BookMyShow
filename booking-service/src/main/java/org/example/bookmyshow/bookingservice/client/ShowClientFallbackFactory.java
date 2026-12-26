package org.example.bookmyshow.bookingservice.client;


import feign.FeignException;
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

                Throwable current = cause;

                // Inspect the complete exception cause chain
                while (current != null) {

                    if (current instanceof FeignException feignException) {

                        if (feignException.status() == 404) {
                            throw new ResponseStatusException(
                                    HttpStatus.NOT_FOUND,
                                    "Show not found with id: " + id,
                                    cause
                            );
                        }

                        break;
                    }

                    current = current.getCause();
                }

                throw new ResponseStatusException(
                        HttpStatus.SERVICE_UNAVAILABLE,
                        "Show Service is temporarily unavailable",
                        cause
                );
            }
        };
    }
}