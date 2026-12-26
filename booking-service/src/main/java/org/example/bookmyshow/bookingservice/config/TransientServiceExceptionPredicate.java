package org.example.bookmyshow.bookingservice.config;


import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.function.Predicate;

public class TransientServiceExceptionPredicate
        implements Predicate<Throwable> {

    @Override
    public boolean test(Throwable throwable) {

        if (throwable instanceof ResponseStatusException ex) {
            return ex.getStatusCode().value()
                    == HttpStatus.SERVICE_UNAVAILABLE.value();
        }

        return false;

    }
}