package org.example.bookmyshow.bookingservice.client;

import org.example.bookmyshow.bookingservice.dto.TheatreSeatPageResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;


//Get theatre details
@FeignClient(
        name = "theatre-service",
        fallbackFactory = TheatreClientFallbackFactory.class
)
public interface TheatreClient {

    @GetMapping("/seats/screen/{screenId}")
    TheatreSeatPageResponse getSeatsByScreenId(
            @PathVariable("screenId") Long screenId,
            @RequestParam("page") int page,
            @RequestParam("size") int size
    );
}