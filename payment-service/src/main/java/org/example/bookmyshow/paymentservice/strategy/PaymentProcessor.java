package org.example.bookmyshow.paymentservice.strategy;

import org.example.bookmyshow.paymentservice.dto.PaymentResult;
import org.example.bookmyshow.paymentservice.entity.Payment;

//Factory pattern usecase - every payment type will implemet same contract
public interface PaymentProcessor {

    PaymentResult process(Payment payment);

}