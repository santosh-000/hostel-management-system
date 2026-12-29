package com.hostel.management.room;

import com.hostel.management.common.ApiResponse;
import com.hostel.management.room.dto.RoomRequest;
import com.hostel.management.room.dto.RoomResponse;
import com.hostel.management.room.dto.UpdateRoomRequest;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/rooms")
public class RoomController {
    private final RoomService roomService;

    public RoomController(RoomService roomService) {
        this.roomService = roomService;
    }

    @GetMapping
    public List<RoomResponse> getRooms() {
        return roomService.getRooms();
    }

    @GetMapping("/{roomNumber}")
    public RoomResponse getRoom(@PathVariable String roomNumber) {
        return roomService.getRoom(roomNumber);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<RoomResponse> createRoom(@Valid @RequestBody RoomRequest request) {
        return ApiResponse.success("Room created successfully", roomService.createRoom(request));
    }

    @PutMapping("/{roomNumber}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<RoomResponse> updateRoom(
            @PathVariable String roomNumber, @Valid @RequestBody UpdateRoomRequest request) {
        return ApiResponse.success("Room updated successfully", roomService.updateRoom(roomNumber, request));
    }

    @DeleteMapping("/{roomNumber}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> deleteRoom(@PathVariable String roomNumber) {
        roomService.deleteRoom(roomNumber);
        return ApiResponse.success("Room deleted successfully", null);
    }
}
