package org.example.bookmyshow.paymentservice.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.example.bookmyshow.paymentservice.enums.PaymentStatus;

@Getter
@AllArgsConstructor
public class PaymentResult {

    private PaymentStatus status;
    private String transactionId;
}