package org.example.bookmyshow.bookingservice;


import org.example.bookmyshow.bookingservice.client.RetryableTheatreClient;
import org.example.bookmyshow.bookingservice.client.TheatreClient;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.times;

@SpringBootTest
class RetryableTheatreClientTest {

    @Autowired
    private RetryableTheatreClient retryableTheatreClient;

    @MockitoBean
    private TheatreClient theatreClient;

    @Test
    void shouldRetryTheatreClientThreeTimes() {
        when(theatreClient.getSeatsByScreenId(1L, 0, 100))
                .thenThrow(new ResponseStatusException(
                        HttpStatus.SERVICE_UNAVAILABLE,
                        "Theatre Service unavailable"
                ));

        assertThrows(
                ResponseStatusException.class,
                () -> retryableTheatreClient.getSeatsByScreenId(1L, 0, 100)
        );

        verify(theatreClient, times(3))
                .getSeatsByScreenId(1L, 0, 100);
    }
}