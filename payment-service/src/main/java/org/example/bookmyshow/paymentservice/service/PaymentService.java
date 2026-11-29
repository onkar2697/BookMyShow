package org.example.bookmyshow.paymentservice.service;

import lombok.RequiredArgsConstructor;
import org.example.bookmyshow.paymentservice.client.BookingClient;
import org.example.bookmyshow.paymentservice.dto.BookingResponse;
import org.example.bookmyshow.paymentservice.dto.PaymentRequest;
import org.example.bookmyshow.paymentservice.dto.PaymentResponse;
import org.example.bookmyshow.paymentservice.dto.PaymentResult;
import org.example.bookmyshow.paymentservice.entity.Payment;
import org.example.bookmyshow.paymentservice.enums.PaymentStatus;
import org.example.bookmyshow.paymentservice.exception.InvalidPaymentRequestException;
import org.example.bookmyshow.paymentservice.exception.PaymentNotFoundException;
import org.example.bookmyshow.paymentservice.factory.PaymentProcessorFactory;
import org.example.bookmyshow.paymentservice.mapper.PaymentMapper;
import org.example.bookmyshow.paymentservice.repository.PaymentRepository;
import org.example.bookmyshow.paymentservice.strategy.PaymentProcessor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final PaymentMapper paymentMapper;
    private final BookingClient bookingClient;
    private final PaymentProcessorFactory paymentProcessorFactory;

    // Initiate payment
    @Transactional
    public PaymentResponse initiatePayment(PaymentRequest request) {

        // Fetch booking from Booking Service
        BookingResponse booking =
                bookingClient.getBookingById(request.getBookingId());

        // Validate booking ownership
        if (!booking.getUserId().equals(request.getUserId())) {
            throw new InvalidPaymentRequestException(
                    "Booking does not belong to this user"
            );
        }

        // Validate booking status
        if (!"PENDING".equalsIgnoreCase(booking.getStatus())) {
            throw new InvalidPaymentRequestException(
                    "Payment is not allowed for this booking"
            );
        }

        // Validate booking amount
        BigDecimal amount = booking.getTotalAmount();

        if (amount == null || amount.signum() <= 0) {
            throw new InvalidPaymentRequestException(
                    "Invalid booking amount"
            );
        }

        // Prevent another payment after successful payment
        if (paymentRepository.existsByBookingIdAndStatus(
                request.getBookingId(), PaymentStatus.SUCCESS)) {

            throw new InvalidPaymentRequestException(
                    "Payment has already been completed for this booking"
            );
        }

        // Return an existing pending payment rather than creating another
        List<Payment> existingPayments =
                paymentRepository.findAllByBookingId(request.getBookingId());

        for (Payment existing : existingPayments) {
            if (existing.getStatus() == PaymentStatus.PENDING) {
                return paymentMapper.toPaymentResponse(existing);
            }
        }

        // Create payment
        Payment payment = new Payment();

        payment.setPaymentReference(UUID.randomUUID().toString());
        payment.setBookingId(booking.getId());
        payment.setUserId(booking.getUserId());
        payment.setAmount(amount);
        payment.setPaymentMethod(request.getPaymentMethod());
        payment.setStatus(PaymentStatus.PENDING);

        Payment savedPayment = paymentRepository.save(payment);

        // Process payment using Factory
        return processPayment(savedPayment);
    }

    // Process payment using the selected processor
    private PaymentResponse processPayment(Payment payment) {

        PaymentProcessor processor =
                paymentProcessorFactory.getProcessor(
                        payment.getPaymentMethod()
                );

        PaymentResult result = processor.process(payment);

        payment.setStatus(result.getStatus());
        payment.setTransactionId(result.getTransactionId());

        if (result.getStatus() == PaymentStatus.SUCCESS) {
            payment.setPaymentTime(LocalDateTime.now());
        }

        Payment updatedPayment = paymentRepository.save(payment);

        // Update Booking Service
        if (result.getStatus() == PaymentStatus.SUCCESS
                || payment.getPaymentMethod().name().equals("COD")) {

            bookingClient.confirmBooking(payment.getBookingId());

        } else if (result.getStatus() == PaymentStatus.FAILED) {

            bookingClient.failBooking(payment.getBookingId());
        }

        return paymentMapper.toPaymentResponse(updatedPayment);
    }

    // Get payment by ID
    @Transactional(readOnly = true)
    public PaymentResponse getPaymentById(Long id) {

        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() ->
                        new PaymentNotFoundException(
                                "Payment not found with id: " + id
                        ));

        return paymentMapper.toPaymentResponse(payment);
    }

    // Get payment by reference
    @Transactional(readOnly = true)
    public PaymentResponse getPaymentByReference(String reference) {

        Payment payment = paymentRepository
                .findByPaymentReference(reference)
                .orElseThrow(() ->
                        new PaymentNotFoundException(
                                "Payment not found: " + reference
                        ));

        return paymentMapper.toPaymentResponse(payment);
    }

    // Get all payments booking
    @Transactional(readOnly = true)
    public List<PaymentResponse> getPaymentsByBookingId(Long bookingId) {

        return paymentRepository.findAllByBookingId(bookingId)
                .stream()
                .map(paymentMapper::toPaymentResponse)
                .toList();
    }
}
