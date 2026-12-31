package com.hostel.management.booking;

import com.hostel.management.booking.dto.BookingResponse;
import com.hostel.management.booking.dto.CheckoutRequest;
import com.hostel.management.booking.dto.CreateBookingRequest;
import com.hostel.management.booking.dto.PaymentRequest;
import com.hostel.management.booking.dto.PaymentResponse;
import com.hostel.management.booking.dto.UpdateBookingRequest;
import com.hostel.management.common.ApiException;
import com.hostel.management.room.Room;
import com.hostel.management.room.RoomRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.temporal.ChronoUnit;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BookingService {
    private final BookingRepository bookings;
    private final RoomRepository rooms;

    public BookingService(BookingRepository bookings, RoomRepository rooms) {
        this.bookings = bookings;
        this.rooms = rooms;
    }

    @Transactional(readOnly = true)
    public List<BookingResponse> getBookings(String email, boolean admin) {
        List<Booking> results = admin
                ? bookings.findAll()
                : bookings.findByEmailIgnoreCaseOrderByCheckInDateDesc(email);
        return results.stream().map(BookingResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public BookingResponse getBooking(String bookingId, String email, boolean admin) {
        Booking booking = findBooking(bookingId);
        requireOwnerOrAdmin(booking, email, admin);
        return BookingResponse.from(booking);
    }

    @Transactional
    public BookingResponse createBooking(CreateBookingRequest request, String actorEmail, boolean admin) {
        String email = admin ? request.email().trim().toLowerCase() : actorEmail;
        Room room = findRoomForUpdate(request.roomNumber().trim());
        room.occupyOneBed();
        BigDecimal totalAmount = calculateTotal(
                room, request.checkInDate(), request.checkOutDate(), request.stayType());
        Booking booking = new Booking(
                request.bookingId(),
                request.guestName().trim(),
                request.guestId(),
                email,
                room.getRoomNumber(),
                request.checkInDate(),
                request.checkOutDate(),
                request.stayType(),
                request.dueDate(),
                totalAmount);
        if (bookings.existsById(booking.getBookingId())) {
            throw new ApiException(HttpStatus.CONFLICT, "Booking id already exists");
        }
        return BookingResponse.from(bookings.save(booking));
    }

    @Transactional
    public BookingResponse updateBooking(
            String bookingId, UpdateBookingRequest request, String email, boolean admin) {
        Booking booking = findBookingForUpdate(bookingId);
        requireOwnerOrAdmin(booking, email, admin);

        boolean wasOccupied = booking.occupiesRoom();
        String oldRoomNumber = booking.getRoomNumber();
        String nextRoomNumber = request.roomNumber() == null
                ? oldRoomNumber
                : request.roomNumber().trim();
        boolean roomChanged = !nextRoomNumber.equals(booking.getRoomNumber());

        String nextEmail = admin && request.email() != null
                ? request.email().trim().toLowerCase()
                : booking.getEmail();
        booking.update(
                request.guestName() == null ? null : request.guestName().trim(),
                request.guestId(),
                nextEmail,
                nextRoomNumber,
                request.checkInDate(),
                request.checkOutDate(),
                request.stayType(),
                request.dueDate(),
                request.status(),
                request.totalAmount());
        boolean nowOccupied = booking.occupiesRoom();
        if (roomChanged) {
            if (nowOccupied) {
                findRoomForUpdate(nextRoomNumber).occupyOneBed();
            }
            if (wasOccupied) {
                findRoomForUpdate(oldRoomNumber).releaseOneBed();
            }
        } else if (wasOccupied && !nowOccupied) {
            findRoomForUpdate(oldRoomNumber).releaseOneBed();
        } else if (!wasOccupied && nowOccupied) {
            findRoomForUpdate(nextRoomNumber).occupyOneBed();
        }
        return BookingResponse.from(booking);
    }

    @Transactional
    public void deleteBooking(String bookingId, String email, boolean admin) {
        Booking booking = findBookingForUpdate(bookingId);
        requireOwnerOrAdmin(booking, email, admin);
        if (booking.occupiesRoom()) {
            findRoomForUpdate(booking.getRoomNumber()).releaseOneBed();
        }
        bookings.delete(booking);
    }

    @Transactional
    public BookingResponse checkout(
            String bookingId, CheckoutRequest request, String email, boolean admin) {
        Booking booking = findBookingForUpdate(bookingId);
        requireOwnerOrAdmin(booking, email, admin);
        if (!booking.occupiesRoom()) {
            throw new ApiException(HttpStatus.CONFLICT, "Booking is already checked out or cancelled");
        }
        booking.checkOut(request.checkOut(), request.dueAmount());
        findRoomForUpdate(booking.getRoomNumber()).releaseOneBed();
        return BookingResponse.from(booking);
    }

    @Transactional
    public PaymentResponse recordPayment(
            String bookingId, PaymentRequest request, String email, boolean admin) {
        Booking booking = findBookingForUpdate(bookingId);
        requireOwnerOrAdmin(booking, email, admin);
        BigDecimal balance = booking.getTotalAmount().subtract(booking.getPaidAmount()).max(BigDecimal.ZERO);
        if (request.amount().compareTo(balance) > 0) {
            throw new ApiException(HttpStatus.CONFLICT, "Payment exceeds the outstanding balance");
        }
        BookingPayment payment = new BookingPayment(
                request.amount(), request.paidAt(), request.method(), request.reference());
        booking.addPayment(payment);
        return PaymentResponse.from(payment);
    }

    private Booking findBooking(String bookingId) {
        return bookings.findById(bookingId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Booking not found"));
    }

    private Booking findBookingForUpdate(String bookingId) {
        return bookings.findByIdForUpdate(bookingId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Booking not found"));
    }

    private Room findRoomForUpdate(String roomNumber) {
        return rooms.findByRoomNumberForUpdate(roomNumber)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Room not found"));
    }

    private BigDecimal calculateTotal(
            Room room, java.time.LocalDate checkIn, java.time.LocalDate checkOut, String stayType) {
        long nights = checkOut == null ? 1 : ChronoUnit.DAYS.between(checkIn, checkOut);
        if (nights <= 0) {
            throw new IllegalArgumentException("Check-out date must be after check-in date");
        }
        if ("MONTHLY".equalsIgnoreCase(stayType)) {
            return room.getPrice()
                    .multiply(BigDecimal.valueOf(nights))
                    .divide(BigDecimal.valueOf(30), 2, RoundingMode.HALF_UP);
        }
        return room.getPrice().multiply(BigDecimal.valueOf(nights)).setScale(2, RoundingMode.HALF_UP);
    }

    private void requireOwnerOrAdmin(Booking booking, String email, boolean admin) {
        if (!admin && !booking.getEmail().equalsIgnoreCase(email)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Booking not found");
        }
    }
}
