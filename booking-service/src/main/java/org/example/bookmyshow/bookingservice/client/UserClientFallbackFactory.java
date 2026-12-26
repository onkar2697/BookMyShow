package org.example.bookmyshow.bookingservice.client;


import feign.FeignException;
import lombok.extern.slf4j.Slf4j;
import org.example.bookmyshow.bookingservice.dto.UserResponse;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

//Circuit breaker configuration
@Component
public class UserClientFallbackFactory implements FallbackFactory<UserClient> {

    @Override
    public UserClient create(Throwable cause) {

        return new UserClient() {
            @Override
            public UserResponse getUserById(Long id) {

                Throwable current = cause;

                while (current != null) {

                    if (current instanceof FeignException feignException) {

                        if (feignException.status() == 404) {
                            throw new ResponseStatusException(
                                    HttpStatus.NOT_FOUND,
                                    "User not found with id: " + id,
                                    cause
                            );
                        }

                        break;
                    }

                    current = current.getCause();
                }

                throw new ResponseStatusException(
                        HttpStatus.SERVICE_UNAVAILABLE,
                        "User Service is temporarily unavailable",
                        cause
                );
            }
        };
    }
}