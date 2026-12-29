package com.hostel.management.complaint;

import com.hostel.management.auth.UserAccountRepository;
import com.hostel.management.complaint.dto.ComplaintResponse;
import com.hostel.management.complaint.dto.CreateComplaintRequest;
import com.hostel.management.complaint.dto.UpdateComplaintRequest;
import com.hostel.management.common.ApiException;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ComplaintService {
    private final ComplaintRepository complaints;
    private final UserAccountRepository users;

    public ComplaintService(ComplaintRepository complaints, UserAccountRepository users) {
        this.complaints = complaints;
        this.users = users;
    }

    @Transactional(readOnly = true)
    public List<ComplaintResponse> getComplaints(String email, boolean admin) {
        List<Complaint> results = admin
                ? complaints.findAll()
                : complaints.findByUserEmailIgnoreCaseOrderByCreatedAtDesc(email);
        return results.stream().map(ComplaintResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public ComplaintResponse getComplaint(String complaintId, String email, boolean admin) {
        Complaint complaint = findComplaint(complaintId);
        requireOwnerOrAdmin(complaint, email, admin);
        return ComplaintResponse.from(complaint);
    }

    @Transactional
    public ComplaintResponse createComplaint(CreateComplaintRequest request, String email, boolean admin) {
        String guestName = admin
                ? request.guestName().trim()
                : users.findByEmailIgnoreCase(email)
                        .map(user -> user.getName())
                        .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Account not found"));
        Complaint complaint = complaints.save(new Complaint(
                email,
                guestName,
                request.category().trim(),
                request.priority().trim().toUpperCase(),
                request.description().trim(),
                request.roomNumber() == null ? null : request.roomNumber().trim()));
        return ComplaintResponse.from(complaint);
    }

    @Transactional
    public ComplaintResponse updateComplaint(
            String complaintId, UpdateComplaintRequest request, String email, boolean admin) {
        Complaint complaint = findComplaint(complaintId);
        requireOwnerOrAdmin(complaint, email, admin);
        complaint.update(
                admin && request.guestName() != null ? request.guestName().trim() : null,
                request.category() == null ? null : request.category().trim(),
                request.priority() == null ? null : request.priority().trim().toUpperCase(),
                request.description() == null ? null : request.description().trim(),
                request.roomNumber() == null ? null : request.roomNumber().trim(),
                admin ? request.status() : null);
        return ComplaintResponse.from(complaint);
    }

    @Transactional
    public void deleteComplaint(String complaintId, String email, boolean admin) {
        Complaint complaint = findComplaint(complaintId);
        requireOwnerOrAdmin(complaint, email, admin);
        complaints.delete(complaint);
    }

    @Transactional
    public ComplaintResponse assignComplaint(String complaintId) {
        Complaint complaint = findComplaint(complaintId);
        complaint.assign(null);
        return ComplaintResponse.from(complaint);
    }

    @Transactional
    public ComplaintResponse resolveComplaint(String complaintId) {
        Complaint complaint = findComplaint(complaintId);
        complaint.resolve();
        return ComplaintResponse.from(complaint);
    }

    private Complaint findComplaint(String complaintId) {
        return complaints.findById(complaintId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Complaint not found"));
    }

    private void requireOwnerOrAdmin(Complaint complaint, String email, boolean admin) {
        if (!admin && !complaint.getUserEmail().equalsIgnoreCase(email)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Complaint not found");
        }
    }
}
