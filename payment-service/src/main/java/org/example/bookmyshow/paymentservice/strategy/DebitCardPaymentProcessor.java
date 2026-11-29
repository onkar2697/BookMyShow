package org.example.bookmyshow.paymentservice.strategy;


import org.example.bookmyshow.paymentservice.dto.PaymentResult;
import org.example.bookmyshow.paymentservice.entity.Payment;
import org.example.bookmyshow.paymentservice.enums.PaymentStatus;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class DebitCardPaymentProcessor implements PaymentProcessor {

    @Override
    public PaymentResult process(Payment payment) {

        String transactionId = "DC-" + UUID.randomUUID();

        // Simulated credit card payment
        return new PaymentResult(PaymentStatus.SUCCESS, transactionId);
    }

}
