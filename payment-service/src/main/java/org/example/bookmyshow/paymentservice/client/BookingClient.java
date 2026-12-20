package org.example.bookmyshow.paymentservice.client;


import org.example.bookmyshow.paymentservice.dto.BookingResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

@FeignClient(name = "booking-service")
public interface BookingClient {

    @GetMapping("/bookings/{id}")
    BookingResponse getBookingById(@PathVariable("id") Long id);

    @PostMapping("/bookings/{id}/confirm")
    void confirmBooking(@PathVariable("id") Long id);

    @PostMapping("/bookings/{id}/fail")
    void failBooking(@PathVariable("id") Long id);
}
