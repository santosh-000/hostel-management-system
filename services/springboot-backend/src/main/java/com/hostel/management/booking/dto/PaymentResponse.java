package com.hostel.management.booking.dto;

import com.hostel.management.booking.BookingPayment;
import java.math.BigDecimal;
import java.time.LocalDate;

public record PaymentResponse(
        String paymentId, BigDecimal amount, LocalDate paidAt, String method, String reference) {
    public static PaymentResponse from(BookingPayment payment) {
        return new PaymentResponse(
                payment.getPaymentId(),
                payment.getAmount(),
                payment.getPaidAt(),
                payment.getMethod(),
                payment.getReference());
    }
}
