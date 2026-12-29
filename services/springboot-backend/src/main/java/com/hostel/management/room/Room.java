package com.hostel.management.room;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.math.BigDecimal;

@Entity
@Table(name = "rooms")
public class Room {
    @Id
    @Column(name = "room_number", length = 30)
    private String roomNumber;

    @Column(name = "room_type", nullable = false, length = 80)
    private String roomType;

    @Column(nullable = false)
    private int capacity;

    @Column(nullable = false)
    private int occupied;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal price;

    @Version
    private long version;

    protected Room() {}

    public Room(String roomNumber, String roomType, int capacity, BigDecimal price) {
        this.roomNumber = roomNumber;
        this.roomType = roomType;
        this.capacity = capacity;
        this.price = price;
        this.occupied = 0;
    }

    public String getRoomNumber() { return roomNumber; }
    public String getRoomType() { return roomType; }
    public int getCapacity() { return capacity; }
    public int getOccupied() { return occupied; }
    public BigDecimal getPrice() { return price; }
    public int getAvailable() { return capacity - occupied; }
    public String getStatus() { return getAvailable() == 0 ? "OCCUPIED" : "AVAILABLE"; }

    public void update(String roomType, int capacity, BigDecimal price) {
        if (capacity < occupied) {
            throw new IllegalArgumentException("Capacity cannot be lower than current occupancy");
        }
        this.roomType = roomType;
        this.capacity = capacity;
        this.price = price;
    }

    public void occupyOneBed() {
        if (occupied >= capacity) {
            throw new IllegalArgumentException("Room is fully occupied");
        }
        occupied++;
    }

    public void releaseOneBed() {
        if (occupied > 0) {
            occupied--;
        }
    }
}
