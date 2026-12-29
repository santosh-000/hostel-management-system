package com.hostel.management.guest;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GuestRepository extends JpaRepository<Guest, String> {
    List<Guest> findByEmailIgnoreCaseOrderByGuestNameAsc(String email);
    Optional<Guest> findByGuestIdAndEmailIgnoreCase(String guestId, String email);
}
