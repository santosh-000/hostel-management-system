package com.hostel.management.booking.dto;

import com.hostel.management.booking.Booking;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record BookingResponse(
        String bookingId,
        String guestName,
        String guestId,
        String email,
        String roomNumber,
        LocalDate checkInDate,
        LocalDate checkOutDate,
        LocalDate checkIn,
        LocalDate checkOut,
        String stayType,
        String status,
        String bookingStatus,
        LocalDate dueDate,
        BigDecimal totalAmount,
        BigDecimal paidAmount,
        BigDecimal dueAmount,
        List<PaymentResponse> payments) {
    public static BookingResponse from(Booking booking) {
        return new BookingResponse(
                booking.getBookingId(),
                booking.getGuestName(),
                booking.getGuestId(),
                booking.getEmail(),
                booking.getRoomNumber(),
                booking.getCheckInDate(),
                booking.getCheckOutDate(),
                booking.getCheckInDate(),
                booking.getCheckOutDate(),
                booking.getStayType(),
                booking.getStatus(),
                booking.getStatus(),
                booking.getDueDate(),
                booking.getTotalAmount(),
                booking.getPaidAmount(),
                booking.getDueAmount(),
                booking.getPayments().stream().map(PaymentResponse::from).toList());
    }
}
