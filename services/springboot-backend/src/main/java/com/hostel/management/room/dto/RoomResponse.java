package com.hostel.management.room.dto;

import com.hostel.management.room.Room;
import java.math.BigDecimal;

public record RoomResponse(
        String roomNumber,
        String roomType,
        int capacity,
        int occupied,
        int available,
        BigDecimal price,
        String status) {
    public static RoomResponse from(Room room) {
        return new RoomResponse(
                room.getRoomNumber(),
                room.getRoomType(),
                room.getCapacity(),
                room.getOccupied(),
                room.getAvailable(),
                room.getPrice(),
                room.getStatus());
    }
}
