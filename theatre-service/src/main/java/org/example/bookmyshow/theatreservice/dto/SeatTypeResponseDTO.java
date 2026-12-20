package org.example.bookmyshow.theatreservice.dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class SeatTypeResponseDTO {

    private Long id;
    private String code;
    private String displayName;
    private String description;
    private boolean active;
    private BigDecimal basePrice;
}
