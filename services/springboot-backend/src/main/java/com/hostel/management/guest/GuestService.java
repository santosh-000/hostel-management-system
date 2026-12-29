package com.hostel.management.guest;

import com.hostel.management.common.ApiException;
import com.hostel.management.guest.dto.GuestRequest;
import com.hostel.management.guest.dto.GuestResponse;
import com.hostel.management.guest.dto.UpdateGuestRequest;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GuestService {
    private final GuestRepository guests;

    public GuestService(GuestRepository guests) {
        this.guests = guests;
    }

    @Transactional(readOnly = true)
    public List<GuestResponse> getGuests(String email, boolean admin) {
        List<Guest> results = admin
                ? guests.findAll()
                : guests.findByEmailIgnoreCaseOrderByGuestNameAsc(email);
        return results.stream().map(GuestResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public GuestResponse getGuest(String guestId, String email, boolean admin) {
        Guest guest = findGuest(guestId);
        requireOwnerOrAdmin(guest, email, admin);
        return GuestResponse.from(guest);
    }

    @Transactional
    public GuestResponse createGuest(GuestRequest request, String actorEmail, boolean admin) {
        String email = admin ? request.email().trim().toLowerCase() : actorEmail;
        if (request.guestId() != null && !request.guestId().isBlank()
                && guests.existsById(request.guestId().trim())) {
            throw new ApiException(HttpStatus.CONFLICT, "Guest id already exists");
        }
        Guest guest = guests.save(new Guest(
                request.guestId(),
                request.guestName().trim(),
                email,
                request.phone(),
                request.checkInDate(),
                request.checkOutDate(),
                request.aadhaarNumber(),
                request.organization(),
                request.emergencyContactName(),
                request.emergencyContactPhone(),
                request.address(),
                request.stayType()));
        return GuestResponse.from(guest);
    }

    @Transactional
    public GuestResponse updateGuest(String guestId, UpdateGuestRequest request, String email, boolean admin) {
        Guest guest = findGuest(guestId);
        requireOwnerOrAdmin(guest, email, admin);
        guest.update(
                request.guestName() == null ? null : request.guestName().trim(),
                admin ? request.email() : null,
                request.phone(),
                request.checkInDate(),
                request.checkOutDate(),
                request.aadhaarNumber(),
                request.organization(),
                request.emergencyContactName(),
                request.emergencyContactPhone(),
                request.address(),
                request.stayType(),
                admin ? request.status() : null);
        return GuestResponse.from(guest);
    }

    @Transactional
    public void deleteGuest(String guestId, String email, boolean admin) {
        Guest guest = findGuest(guestId);
        requireOwnerOrAdmin(guest, email, admin);
        guests.delete(guest);
    }

    @Transactional
    public GuestResponse transition(String guestId, String action) {
        Guest guest = findGuest(guestId);
        switch (action) {
            case "approve" -> requireStatusAndSet(guest, "PENDING_APPROVAL", "APPROVED");
            case "reject" -> requireStatusAndSet(guest, "PENDING_APPROVAL", "REJECTED");
            case "checkin" -> requireStatusAndSet(guest, "APPROVED", "CHECKED_IN");
            case "checkout" -> requireStatusAndSet(guest, "CHECKED_IN", "CHECKED_OUT");
            default -> throw new IllegalArgumentException("Unsupported guest action");
        }
        return GuestResponse.from(guest);
    }

    private void requireStatusAndSet(Guest guest, String expected, String next) {
        if (!expected.equalsIgnoreCase(guest.getStatus())) {
            throw new ApiException(
                    HttpStatus.CONFLICT,
                    "Guest must be " + expected.replace('_', ' ').toLowerCase() + " before this action");
        }
        guest.setStatus(next);
    }

    private Guest findGuest(String guestId) {
        return guests.findById(guestId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Guest not found"));
    }

    private void requireOwnerOrAdmin(Guest guest, String email, boolean admin) {
        if (!admin && !guest.getEmail().equalsIgnoreCase(email)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Guest not found");
        }
    }
}
