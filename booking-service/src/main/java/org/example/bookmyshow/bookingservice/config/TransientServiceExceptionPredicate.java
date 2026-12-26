package org.example.bookmyshow.bookingservice.config;


import feign.FeignException;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.function.Predicate;

public class TransientServiceExceptionPredicate
        implements Predicate<Throwable> {

    @Override
    public boolean test(Throwable throwable) {

        Throwable current = throwable;

        while (current != null) {

            if (current instanceof FeignException feignException) {
                return feignException.status() == 503;
            }

            if (current instanceof ResponseStatusException ex) {
                return ex.getStatusCode().value()
                        == HttpStatus.SERVICE_UNAVAILABLE.value();
            }

            current = current.getCause();
        }

        return false;
    }
}