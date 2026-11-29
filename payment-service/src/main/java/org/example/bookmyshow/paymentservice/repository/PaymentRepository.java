package org.example.bookmyshow.paymentservice.repository;

import org.example.bookmyshow.paymentservice.entity.Payment;
import org.example.bookmyshow.paymentservice.enums.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    Optional<Payment> findByPaymentReference(String paymentReference);

    List<Payment> findAllByBookingId(Long bookingId);

    boolean existsByBookingIdAndStatus(
            Long bookingId,
            PaymentStatus status
    );
}