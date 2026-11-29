package org.example.bookmyshow.paymentservice.strategy;


import org.example.bookmyshow.paymentservice.dto.PaymentResult;
import org.example.bookmyshow.paymentservice.entity.Payment;
import org.example.bookmyshow.paymentservice.enums.PaymentStatus;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class NetBankingProcessor implements PaymentProcessor {

    @Override
    public PaymentResult process(Payment payment) {

        String transactionId = "NB-" + UUID.randomUUID();

        // Simulated Net Banking payment
        return new PaymentResult(PaymentStatus.SUCCESS, transactionId);
    }
}

