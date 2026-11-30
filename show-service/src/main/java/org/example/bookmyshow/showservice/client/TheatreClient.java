package org.example.bookmyshow.showservice.client;


import org.example.bookmyshow.showservice.dto.ScreenResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "theatre-service")
public interface TheatreClient {

    @GetMapping("/screens/{id}")
    ScreenResponse getScreenById(@PathVariable("id") Long id);
}
