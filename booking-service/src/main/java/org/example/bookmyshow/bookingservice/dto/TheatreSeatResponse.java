package org.example.bookmyshow.bookingservice.dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class TheatreSeatResponse {

    private Long id;
    private String seatNumber;
    private Integer rowNumber;
    private Integer columnNumber;
    private boolean active;

    private Long screenId;
    private String screenName;

    private Long seatTypeId;
    private String seatType;

    private BigDecimal basePrice;
}