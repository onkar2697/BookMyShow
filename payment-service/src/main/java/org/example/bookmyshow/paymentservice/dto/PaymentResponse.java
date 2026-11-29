package org.example.bookmyshow.paymentservice.dto;

import lombok.Builder;
import lombok.Getter;
import org.example.bookmyshow.paymentservice.enums.PaymentMethod;
import org.example.bookmyshow.paymentservice.enums.PaymentStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Builder
public class PaymentResponse {

    private Long id;
    private String paymentReference;
    private Long bookingId;
    private Long userId;
    private BigDecimal amount;
    private PaymentMethod paymentMethod;
    private PaymentStatus status;
    private String transactionId;
    private LocalDateTime paymentTime;
    private LocalDateTime createdAt;
}