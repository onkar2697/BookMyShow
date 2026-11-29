package org.example.bookmyshow.paymentservice.factory;

import lombok.RequiredArgsConstructor;
import org.example.bookmyshow.paymentservice.enums.PaymentMethod;
import org.example.bookmyshow.paymentservice.exception.InvalidPaymentRequestException;
import org.example.bookmyshow.paymentservice.strategy.*;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class PaymentProcessorFactory {

    private final UpiPaymentProcessor upiPaymentProcessor;
    private final CreditCardPaymentProcessor creditCardPaymentProcessor;
    private final DebitCardPaymentProcessor debitCardPaymentProcessor;
    private final CashOnDeliveryProcessor cashOnDeliveryProcessor;

    public PaymentProcessor getProcessor(PaymentMethod paymentMethod) {

        return switch (paymentMethod) {
            case UPI -> upiPaymentProcessor;
            case CREDIT_CARD -> creditCardPaymentProcessor;
            case DEBIT_CARD -> debitCardPaymentProcessor;
            case COD -> cashOnDeliveryProcessor;
            default -> throw new InvalidPaymentRequestException(
                    "Unsupported payment method"
            );
        };
    }
}