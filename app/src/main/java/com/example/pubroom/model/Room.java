
package com.example.pubroom.model;

public class Room {

    private int roomId;
    private String roomName;
    private int capacity;
    private String location;
    private String facilities;
    private boolean availability;

    public Room(int roomId, String roomName, int capacity,
                String location, String facilities,
                boolean availability) {
        this.roomId = roomId;
        this.roomName = roomName;
        this.capacity = capacity;
        this.location = location;
        this.facilities = facilities;
        this.availability = availability;
    }

    public int getRoomId() {
        return roomId;
    }

    public String getRoomName() {
        return roomName;
    }

    public int getCapacity() {
        return capacity;
    }

    public String getLocation() {
        return location;
    }

    public String getFacilities() {
        return facilities;
    }

    public boolean isAvailable() {
        return availability;
    }

    public void setAvailability(boolean availability) {
        this.availability = availability;
    }
}
