package com.hostel.management.complaint;

import com.hostel.management.common.ApiResponse;
import com.hostel.management.complaint.dto.ComplaintResponse;
import com.hostel.management.complaint.dto.CreateComplaintRequest;
import com.hostel.management.complaint.dto.UpdateComplaintRequest;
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
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/complaints")
public class ComplaintController {
    private final ComplaintService complaintService;

    public ComplaintController(ComplaintService complaintService) {
        this.complaintService = complaintService;
    }

    @GetMapping
    public List<ComplaintResponse> getComplaints(Authentication authentication) {
        return complaintService.getComplaints(authentication.getName(), isAdmin(authentication));
    }

    @GetMapping("/{complaintId}")
    public ComplaintResponse getComplaint(
            @PathVariable String complaintId, Authentication authentication) {
        return complaintService.getComplaint(
                complaintId, authentication.getName(), isAdmin(authentication));
    }

    @PostMapping
    public ApiResponse<ComplaintResponse> createComplaint(
            @Valid @RequestBody CreateComplaintRequest request,
            Authentication authentication,
            @RequestAttribute(name = "authenticatedUserName", required = false) String userName) {
        return ApiResponse.success(
                "Complaint created successfully",
                complaintService.createComplaint(
                        request,
                        authentication.getName(),
                        userName == null ? authentication.getName() : userName,
                        isAdmin(authentication)));
    }

    @PutMapping("/{complaintId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<ComplaintResponse> updateComplaint(
            @PathVariable String complaintId,
            @Valid @RequestBody UpdateComplaintRequest request,
            Authentication authentication) {
        return ApiResponse.success(
                "Complaint updated successfully",
                complaintService.updateComplaint(
                        complaintId, request, authentication.getName(), true));
    }

    @DeleteMapping("/{complaintId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> deleteComplaint(
            @PathVariable String complaintId, Authentication authentication) {
        complaintService.deleteComplaint(complaintId, authentication.getName(), true);
        return ApiResponse.success("Complaint deleted successfully", null);
    }

    @PostMapping("/{complaintId}/assign")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<ComplaintResponse> assign(@PathVariable String complaintId) {
        return ApiResponse.success("Complaint assigned", complaintService.assignComplaint(complaintId));
    }

    @PostMapping("/{complaintId}/resolve")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<ComplaintResponse> resolve(@PathVariable String complaintId) {
        return ApiResponse.success("Complaint resolved", complaintService.resolveComplaint(complaintId));
    }

    private boolean isAdmin(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
    }
}
