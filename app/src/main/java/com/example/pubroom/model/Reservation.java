
package com.example.pubroom.model;

public class Reservation {

    private String reservationId;
    private String userId;
    private String fullName;
    private String batch;
    private String studentId;
    private String studentIdImage;
    private String location;
    private String roomName;
    private String bookingDate;
    private String startTime;
    private String endTime;
    private String purpose;
    private int participantCount;
    private String status;

    // Firebase empty constructor
    public Reservation() {
    }

    // Original SQLite constructor
    public Reservation(
            int reservationId,
            String fullName,
            String batch,
            String studentId,
            String studentIdImage,
            String location,
            String roomName,
            String bookingDate,
            String startTime,
            String endTime,
            String purpose,
            int participantCount,
            String status
    ) {
        this.reservationId = String.valueOf(reservationId);
        this.fullName = fullName;
        this.batch = batch;
        this.studentId = studentId;
        this.studentIdImage = studentIdImage;
        this.location = location;
        this.roomName = roomName;
        this.bookingDate = bookingDate;
        this.startTime = startTime;
        this.endTime = endTime;
        this.purpose = purpose;
        this.participantCount = participantCount;
        this.status = status;
    }

    // Firebase constructor
    public Reservation(
            String reservationId,
            String userId,
            String fullName,
            String batch,
            String studentId,
            String studentIdImage,
            String location,
            String roomName,
            String bookingDate,
            String startTime,
            String endTime,
            String purpose,
            int participantCount,
            String status
    ) {
        this.reservationId = reservationId;
        this.userId = userId;
        this.fullName = fullName;
        this.batch = batch;
        this.studentId = studentId;
        this.studentIdImage = studentIdImage;
        this.location = location;
        this.roomName = roomName;
        this.bookingDate = bookingDate;
        this.startTime = startTime;
        this.endTime = endTime;
        this.purpose = purpose;
        this.participantCount = participantCount;
        this.status = status;
    }

    public String getReservationId() {
        return reservationId;
    }

    public void setReservationId(String reservationId) {
        this.reservationId = reservationId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getBatch() {
        return batch;
    }

    public void setBatch(String batch) {
        this.batch = batch;
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public String getStudentIdImage() {
        return studentIdImage;
    }

    public void setStudentIdImage(String studentIdImage) {
        this.studentIdImage = studentIdImage;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getRoomName() {
        return roomName;
    }

    public void setRoomName(String roomName) {
        this.roomName = roomName;
    }

    public String getBookingDate() {
        return bookingDate;
    }

    public void setBookingDate(String bookingDate) {
        this.bookingDate = bookingDate;
    }

    public String getStartTime() {
        return startTime;
    }

    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }

    public String getEndTime() {
        return endTime;
    }

    public void setEndTime(String endTime) {
        this.endTime = endTime;
    }

    public String getPurpose() {
        return purpose;
    }

    public void setPurpose(String purpose) {
        this.purpose = purpose;
    }

    public int getParticipantCount() {
        return participantCount;
    }

    public void setParticipantCount(int participantCount) {
        this.participantCount = participantCount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
