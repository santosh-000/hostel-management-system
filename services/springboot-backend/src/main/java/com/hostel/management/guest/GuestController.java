package com.hostel.management.guest;

import com.hostel.management.common.ApiResponse;
import com.hostel.management.guest.dto.GuestRequest;
import com.hostel.management.guest.dto.GuestResponse;
import com.hostel.management.guest.dto.UpdateGuestRequest;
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
@RequestMapping("/api/guests")
public class GuestController {
    private final GuestService guestService;

    public GuestController(GuestService guestService) {
        this.guestService = guestService;
    }

    @GetMapping
    public List<GuestResponse> getGuests(Authentication authentication) {
        return guestService.getGuests(authentication.getName(), isAdmin(authentication));
    }

    @GetMapping("/{guestId}")
    public GuestResponse getGuest(@PathVariable String guestId, Authentication authentication) {
        return guestService.getGuest(guestId, authentication.getName(), isAdmin(authentication));
    }

    @PostMapping("/registration")
    public ApiResponse<GuestResponse> registerGuest(
            @Valid @RequestBody GuestRequest request, Authentication authentication) {
        return ApiResponse.success(
                "Guest registration submitted",
                guestService.createGuest(request, authentication.getName(), isAdmin(authentication)));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<GuestResponse> createGuest(@Valid @RequestBody GuestRequest request) {
        return ApiResponse.success(
                "Guest created successfully", guestService.createGuest(request, request.email(), true));
    }

    @PutMapping("/{guestId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<GuestResponse> updateGuest(
            @PathVariable String guestId,
            @Valid @RequestBody UpdateGuestRequest request,
            Authentication authentication) {
        return ApiResponse.success(
                "Guest updated successfully",
                guestService.updateGuest(guestId, request, authentication.getName(), true));
    }

    @DeleteMapping("/{guestId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> deleteGuest(@PathVariable String guestId, Authentication authentication) {
        guestService.deleteGuest(guestId, authentication.getName(), true);
        return ApiResponse.success("Guest deleted successfully", null);
    }

    @PostMapping("/{guestId}/approve")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<GuestResponse> approve(@PathVariable String guestId) {
        return transition(guestId, "approve", "Guest approved");
    }

    @PostMapping("/{guestId}/reject")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<GuestResponse> reject(@PathVariable String guestId) {
        return transition(guestId, "reject", "Guest rejected");
    }

    @PostMapping("/{guestId}/checkin")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<GuestResponse> checkIn(@PathVariable String guestId) {
        return transition(guestId, "checkin", "Guest checked in");
    }

    @PostMapping("/{guestId}/checkout")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<GuestResponse> checkOut(@PathVariable String guestId) {
        return transition(guestId, "checkout", "Guest checked out");
    }

    private ApiResponse<GuestResponse> transition(String guestId, String action, String message) {
        return ApiResponse.success(message, guestService.transition(guestId, action));
    }

    private boolean isAdmin(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
    }
}
