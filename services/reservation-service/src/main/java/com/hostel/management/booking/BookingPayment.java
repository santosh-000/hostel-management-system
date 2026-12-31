package com.hostel.management.booking;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "booking_payments")
public class BookingPayment {
    @Id
    @Column(name = "payment_id", length = 50)
    private String paymentId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "booking_id", nullable = false)
    private Booking booking;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Column(name = "paid_at", nullable = false)
    private LocalDate paidAt;

    @Column(nullable = false, length = 40)
    private String method;

    @Column(length = 120)
    private String reference;

    protected BookingPayment() {}

    public BookingPayment(BigDecimal amount, LocalDate paidAt, String method, String reference) {
        this.paymentId = "PAY-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        this.amount = amount;
        this.paidAt = paidAt == null ? LocalDate.now() : paidAt;
        this.method = method == null || method.isBlank() ? "CASH" : method.trim();
        this.reference = reference == null ? null : reference.trim();
    }

    public String getPaymentId() { return paymentId; }
    public BigDecimal getAmount() { return amount; }
    public LocalDate getPaidAt() { return paidAt; }
    public String getMethod() { return method; }
    public String getReference() { return reference; }
    void setBooking(Booking booking) { this.booking = booking; }
}
