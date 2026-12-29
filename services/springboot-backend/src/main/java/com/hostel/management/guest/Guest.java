package com.hostel.management.guest;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "guests")
public class Guest {
    @Id
    @Column(name = "guest_id", length = 50)
    private String guestId;

    @Column(name = "guest_name", nullable = false, length = 120)
    private String guestName;

    @Column(nullable = false, length = 254)
    private String email;

    @Column(length = 40)
    private String phone;

    @Column(name = "check_in_date")
    private LocalDate checkInDate;

    @Column(name = "check_out_date")
    private LocalDate checkOutDate;

    @Column(name = "aadhaar_number", length = 24)
    private String aadhaarNumber;

    @Column(length = 120)
    private String organization;

    @Column(name = "emergency_contact_name", length = 120)
    private String emergencyContactName;

    @Column(name = "emergency_contact_phone", length = 40)
    private String emergencyContactPhone;

    @Column(length = 500)
    private String address;

    @Column(name = "stay_type", length = 50)
    private String stayType;

    @Column(nullable = false, length = 30)
    private String status;

    @Version
    private long version;

    protected Guest() {}

    public Guest(
            String guestId,
            String guestName,
            String email,
            String phone,
            LocalDate checkInDate,
            LocalDate checkOutDate,
            String aadhaarNumber,
            String organization,
            String emergencyContactName,
            String emergencyContactPhone,
            String address,
            String stayType) {
        this.guestId = guestId == null || guestId.isBlank()
                ? "GST-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase()
                : guestId.trim();
        this.guestName = guestName;
        this.email = email.trim().toLowerCase();
        this.phone = phone;
        this.checkInDate = checkInDate;
        this.checkOutDate = checkOutDate;
        this.aadhaarNumber = aadhaarNumber;
        this.organization = organization;
        this.emergencyContactName = emergencyContactName;
        this.emergencyContactPhone = emergencyContactPhone;
        this.address = address;
        this.stayType = stayType;
        this.status = "PENDING_APPROVAL";
    }

    public String getGuestId() { return guestId; }
    public String getGuestName() { return guestName; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public LocalDate getCheckInDate() { return checkInDate; }
    public LocalDate getCheckOutDate() { return checkOutDate; }
    public String getAadhaarNumber() { return aadhaarNumber; }
    public String getOrganization() { return organization; }
    public String getEmergencyContactName() { return emergencyContactName; }
    public String getEmergencyContactPhone() { return emergencyContactPhone; }
    public String getAddress() { return address; }
    public String getStayType() { return stayType; }
    public String getStatus() { return status; }

    public void update(
            String guestName,
            String email,
            String phone,
            LocalDate checkInDate,
            LocalDate checkOutDate,
            String aadhaarNumber,
            String organization,
            String emergencyContactName,
            String emergencyContactPhone,
            String address,
            String stayType,
            String status) {
        if (guestName != null) this.guestName = guestName;
        if (email != null) this.email = email.trim().toLowerCase();
        if (phone != null) this.phone = phone;
        if (checkInDate != null) this.checkInDate = checkInDate;
        if (checkOutDate != null) this.checkOutDate = checkOutDate;
        if (aadhaarNumber != null) this.aadhaarNumber = aadhaarNumber;
        if (organization != null) this.organization = organization;
        if (emergencyContactName != null) this.emergencyContactName = emergencyContactName;
        if (emergencyContactPhone != null) this.emergencyContactPhone = emergencyContactPhone;
        if (address != null) this.address = address;
        if (stayType != null) this.stayType = stayType;
        if (status != null) this.status = status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
