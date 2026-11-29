package org.example.bookmyshow.paymentservice.dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class BookingResponse {

    private Long id;
    private String bookingReference;
    private Long userId;
    private Long showId;
    private BigDecimal totalAmount;
    private String status;
}