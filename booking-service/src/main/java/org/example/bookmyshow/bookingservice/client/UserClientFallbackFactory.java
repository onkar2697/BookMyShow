package org.example.bookmyshow.bookingservice.client;


import org.example.bookmyshow.bookingservice.dto.UserResponse;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

//Circuit breaker configuration
@Component
public class UserClientFallbackFactory
        implements FallbackFactory<UserClient> {

    @Override
    public UserClient create(Throwable cause) {

        return new UserClient() {

            @Override
            public UserResponse getUserById(Long id) {

                throw new ResponseStatusException(
                        HttpStatus.SERVICE_UNAVAILABLE,
                        "User Service is temporarily unavailable",
                        cause
                );
            }
        };
    }
}