package com.hostel.management.booking;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "bookings")
public class Booking {
    @Id
    @Column(name = "booking_id", length = 50)
    private String bookingId;

    @Column(name = "guest_name", nullable = false, length = 120)
    private String guestName;

    @Column(name = "guest_id", length = 50)
    private String guestId;

    @Column(nullable = false, length = 254)
    private String email;

    @Column(name = "room_number", nullable = false, length = 30)
    private String roomNumber;

    @Column(name = "check_in_date", nullable = false)
    private LocalDate checkInDate;

    @Column(name = "check_out_date")
    private LocalDate checkOutDate;

    @Column(name = "stay_type", nullable = false, length = 50)
    private String stayType;

    @Column(name = "booking_status", nullable = false, length = 30)
    private String status;

    @Column(name = "due_date")
    private LocalDate dueDate;

    @Column(name = "total_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal totalAmount;

    @Column(name = "paid_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal paidAmount;

    @Column(name = "due_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal dueAmount;

    @OneToMany(mappedBy = "booking", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("paidAt ASC")
    private List<BookingPayment> payments = new ArrayList<>();

    @Version
    private long version;

    protected Booking() {}

    public Booking(
            String bookingId,
            String guestName,
            String guestId,
            String email,
            String roomNumber,
            LocalDate checkInDate,
            LocalDate checkOutDate,
            String stayType,
            LocalDate dueDate,
            BigDecimal totalAmount) {
        this.bookingId = bookingId == null || bookingId.isBlank()
                ? "BKG-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase()
                : bookingId.trim();
        this.guestName = guestName;
        this.guestId = guestId;
        this.email = email;
        this.roomNumber = roomNumber;
        this.checkInDate = checkInDate;
        this.checkOutDate = checkOutDate;
        this.stayType = stayType == null || stayType.isBlank() ? "DAILY" : stayType.trim().toUpperCase();
        this.dueDate = dueDate;
        this.totalAmount = money(totalAmount);
        this.paidAmount = BigDecimal.ZERO;
        this.dueAmount = this.totalAmount;
        this.status = "CONFIRMED";
    }

    public String getBookingId() { return bookingId; }
    public String getGuestName() { return guestName; }
    public String getGuestId() { return guestId; }
    public String getEmail() { return email; }
    public String getRoomNumber() { return roomNumber; }
    public LocalDate getCheckInDate() { return checkInDate; }
    public LocalDate getCheckOutDate() { return checkOutDate; }
    public String getStayType() { return stayType; }
    public String getStatus() { return status; }
    public LocalDate getDueDate() { return dueDate; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public BigDecimal getPaidAmount() { return paidAmount; }
    public BigDecimal getDueAmount() { return dueAmount; }
    public List<BookingPayment> getPayments() { return payments; }

    public boolean occupiesRoom() {
        return !"CHECKED_OUT".equalsIgnoreCase(status) && !"CANCELLED".equalsIgnoreCase(status);
    }

    public void update(
            String guestName,
            String guestId,
            String email,
            String roomNumber,
            LocalDate checkInDate,
            LocalDate checkOutDate,
            String stayType,
            LocalDate dueDate,
            String status,
            BigDecimal totalAmount) {
        if (guestName != null) this.guestName = guestName;
        if (guestId != null) this.guestId = guestId;
        if (email != null) this.email = email;
        if (roomNumber != null) this.roomNumber = roomNumber;
        if (checkInDate != null) this.checkInDate = checkInDate;
        if (checkOutDate != null) this.checkOutDate = checkOutDate;
        if (stayType != null) this.stayType = stayType.trim().toUpperCase();
        if (dueDate != null) this.dueDate = dueDate;
        if (status != null) this.status = status;
        if (totalAmount != null) {
            this.totalAmount = money(totalAmount);
            this.dueAmount = this.totalAmount.subtract(this.paidAmount).max(BigDecimal.ZERO);
        }
    }

    public void checkOut(LocalDate checkOutDate, BigDecimal dueAmount) {
        this.checkOutDate = checkOutDate == null ? LocalDate.now() : checkOutDate;
        if (dueAmount != null) {
            this.dueAmount = money(dueAmount);
        }
        this.status = "CHECKED_OUT";
    }

    public void addPayment(BookingPayment payment) {
        payments.add(payment);
        payment.setBooking(this);
        this.paidAmount = this.paidAmount.add(payment.getAmount());
        this.dueAmount = this.totalAmount.subtract(this.paidAmount).max(BigDecimal.ZERO);
    }

    private static BigDecimal money(BigDecimal amount) {
        return amount == null ? BigDecimal.ZERO : amount;
    }
}
