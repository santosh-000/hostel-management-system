package com.hostel.management.booking;

import com.hostel.management.booking.dto.BookingResponse;
import com.hostel.management.booking.dto.CheckoutRequest;
import com.hostel.management.booking.dto.CreateBookingRequest;
import com.hostel.management.booking.dto.PaymentRequest;
import com.hostel.management.booking.dto.PaymentResponse;
import com.hostel.management.booking.dto.UpdateBookingRequest;
import com.hostel.management.common.ApiResponse;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {
    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @GetMapping
    public List<BookingResponse> getBookings(Authentication authentication) {
        boolean admin = isAdmin(authentication);
        return bookingService.getBookings(authentication.getName(), admin);
    }

    @GetMapping("/{bookingId}")
    public BookingResponse getBooking(@PathVariable String bookingId, Authentication authentication) {
        return bookingService.getBooking(bookingId, authentication.getName(), isAdmin(authentication));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<BookingResponse> createBooking(
            @Valid @RequestBody CreateBookingRequest request, Authentication authentication) {
        return ApiResponse.success(
                "Booking created successfully",
                bookingService.createBooking(request, authentication.getName(), true));
    }

    @PutMapping("/{bookingId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<BookingResponse> updateBooking(
            @PathVariable String bookingId,
            @Valid @RequestBody UpdateBookingRequest request,
            Authentication authentication) {
        return ApiResponse.success(
                "Booking updated successfully",
                bookingService.updateBooking(bookingId, request, authentication.getName(), true));
    }

    @DeleteMapping("/{bookingId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> deleteBooking(
            @PathVariable String bookingId, Authentication authentication) {
        bookingService.deleteBooking(bookingId, authentication.getName(), true);
        return ApiResponse.success("Booking deleted successfully", null);
    }

    @PostMapping("/{bookingId}/checkout")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<BookingResponse> checkout(
            @PathVariable String bookingId,
            @Valid @RequestBody CheckoutRequest request,
            Authentication authentication) {
        return ApiResponse.success(
                "Guest checked out successfully",
                bookingService.checkout(bookingId, request, authentication.getName(), true));
    }

    @PostMapping("/{bookingId}/payments")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<PaymentResponse> recordPayment(
            @PathVariable String bookingId,
            @Valid @RequestBody PaymentRequest request,
            Authentication authentication) {
        return ApiResponse.success(
                "Payment recorded successfully",
                bookingService.recordPayment(bookingId, request, authentication.getName(), true));
    }

    private boolean isAdmin(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
    }
}
