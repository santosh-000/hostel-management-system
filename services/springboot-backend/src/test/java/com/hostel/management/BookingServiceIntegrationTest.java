package com.hostel.management;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.hostel.management.booking.BookingRepository;
import com.hostel.management.booking.BookingService;
import com.hostel.management.booking.dto.CheckoutRequest;
import com.hostel.management.booking.dto.CreateBookingRequest;
import com.hostel.management.common.ApiException;
import com.hostel.management.room.RoomRepository;
import com.hostel.management.room.RoomService;
import com.hostel.management.room.dto.RoomRequest;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class BookingServiceIntegrationTest {
    @Autowired
    private RoomService roomService;

    @Autowired
    private BookingService bookingService;

    @Autowired
    private RoomRepository roomRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @BeforeEach
    void clearData() {
        bookingRepository.deleteAll();
        roomRepository.deleteAll();
    }

    @Test
    void bookingInventoryChangesAreAtomicAndCheckoutIsIdempotentlyRejected() {
        roomService.createRoom(new RoomRequest(
                "101", "Single", 1, new BigDecimal("100.00")));

        CreateBookingRequest bookingRequest = new CreateBookingRequest(
                "BK-ONE",
                "Test Guest",
                "GST-ONE",
                "guest@example.com",
                "101",
                LocalDate.of(2026, 12, 30),
                null,
                "DAILY",
                LocalDate.of(2026, 12, 30),
                new BigDecimal("100.00"));
        bookingService.createBooking(bookingRequest, "admin@example.com", true);

        assertThrows(IllegalArgumentException.class, () -> bookingService.createBooking(
                new CreateBookingRequest(
                        "BK-TWO",
                        "Second Guest",
                        "GST-TWO",
                        "second@example.com",
                        "101",
                        LocalDate.of(2026, 12, 30),
                        null,
                        "DAILY",
                        LocalDate.of(2026, 12, 30),
                        BigDecimal.ZERO),
                "admin@example.com",
                true));
        assertEquals(1, bookingRepository.count());
        assertEquals(1, roomRepository.findById("101").orElseThrow().getOccupied());

        bookingService.checkout(
                "BK-ONE",
                new CheckoutRequest(LocalDate.of(2026, 12, 31), BigDecimal.ZERO),
                "admin@example.com",
                true);
        assertEquals(0, roomRepository.findById("101").orElseThrow().getOccupied());
        assertThrows(ApiException.class, () -> bookingService.checkout(
                "BK-ONE",
                new CheckoutRequest(LocalDate.of(2027, 1, 1), BigDecimal.ZERO),
                "admin@example.com",
                true));
        assertEquals(0, roomRepository.findById("101").orElseThrow().getOccupied());
    }
}
