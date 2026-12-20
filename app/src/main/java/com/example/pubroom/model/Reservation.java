
package com.example.pubroom.model;

public class Reservation {

    private int reservationId;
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
            String status) {

        this.reservationId = reservationId;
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

    public int getReservationId() {
        return reservationId;
    }

    public String getFullName() {
        return fullName;
    }

    public String getBatch() {
        return batch;
    }

    public String getStudentId() {
        return studentId;
    }

    public String getStudentIdImage() {
        return studentIdImage;
    }

    public String getLocation() {
        return location;
    }

    public String getRoomName() {
        return roomName;
    }

    public String getBookingDate() {
        return bookingDate;
    }

    public String getStartTime() {
        return startTime;
    }

    public String getEndTime() {
        return endTime;
    }

    public String getPurpose() {
        return purpose;
    }

    public int getParticipantCount() {
        return participantCount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
