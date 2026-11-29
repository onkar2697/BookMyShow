package org.example.bookmyshow.paymentservice.dto;


import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.example.bookmyshow.paymentservice.enums.PaymentMethod;

@Getter
@Setter
public class PaymentRequest {

    @NotNull
    private Long bookingId;

    @NotNull
    private Long userId;

    @NotNull
    private PaymentMethod paymentMethod;
}