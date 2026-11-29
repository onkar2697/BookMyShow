package org.example.bookmyshow.paymentservice.strategy;


import org.example.bookmyshow.paymentservice.dto.PaymentResult;
import org.example.bookmyshow.paymentservice.entity.Payment;
import org.example.bookmyshow.paymentservice.enums.PaymentStatus;
import org.springframework.stereotype.Component;

@Component
public class CashOnDeliveryProcessor implements PaymentProcessor {

    @Override
    public PaymentResult process(Payment payment) {

        // COD is not collected at booking time
        return new PaymentResult(PaymentStatus.PENDING, null);
    }
}