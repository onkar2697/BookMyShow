package org.example.bookmyshow.bookingservice.client;


import lombok.extern.slf4j.Slf4j;
import org.example.bookmyshow.bookingservice.dto.UserResponse;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

//Circuit breaker configuration
@Slf4j
@Component
public class UserClientFallbackFactory
        implements FallbackFactory<UserClient> {

    @Override
    public UserClient create(Throwable cause) {

        log.error("User Service Feign call failed. Root cause:", cause);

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