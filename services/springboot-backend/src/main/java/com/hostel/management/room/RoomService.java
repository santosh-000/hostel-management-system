package com.hostel.management.room;

import com.hostel.management.common.ApiException;
import com.hostel.management.room.dto.RoomRequest;
import com.hostel.management.room.dto.RoomResponse;
import com.hostel.management.room.dto.UpdateRoomRequest;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RoomService {
    private final RoomRepository rooms;

    public RoomService(RoomRepository rooms) {
        this.rooms = rooms;
    }

    @Transactional(readOnly = true)
    public List<RoomResponse> getRooms() {
        return rooms.findAll().stream().map(RoomResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public RoomResponse getRoom(String roomNumber) {
        return RoomResponse.from(findRoom(roomNumber));
    }

    @Transactional
    public RoomResponse createRoom(RoomRequest request) {
        String roomNumber = request.roomNumber().trim();
        if (rooms.existsById(roomNumber)) {
            throw new ApiException(HttpStatus.CONFLICT, "Room number already exists");
        }
        Room room = rooms.save(new Room(
                roomNumber, request.roomType().trim(), request.capacity(), request.price()));
        return RoomResponse.from(room);
    }

    @Transactional
    public RoomResponse updateRoom(String roomNumber, UpdateRoomRequest request) {
        Room room = findRoomForUpdate(roomNumber);
        room.update(request.roomType().trim(), request.capacity(), request.price());
        return RoomResponse.from(room);
    }

    @Transactional
    public void deleteRoom(String roomNumber) {
        Room room = findRoomForUpdate(roomNumber);
        if (room.getOccupied() > 0) {
            throw new ApiException(HttpStatus.CONFLICT, "A room with active occupants cannot be deleted");
        }
        rooms.delete(room);
    }

    private Room findRoom(String roomNumber) {
        return rooms.findById(roomNumber)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Room not found"));
    }

    private Room findRoomForUpdate(String roomNumber) {
        return rooms.findByRoomNumberForUpdate(roomNumber)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Room not found"));
    }
}
