package model;

import java.sql.Timestamp;
import java.util.List;

public class Booking {
    private int bookingId;
    private int userId;
    private int roomId;
    private int attendees;
    private Timestamp startTime;
    private Timestamp endTime;
    private double totalPrice;
    private BookingStatus status;
    private String rejectionReason;
    private Timestamp createdAt;
    private String preparationStatus;
    private List<BookingEquipment> equipments;
    private List<BookingService> services;
    private Feedback feedback;

    public enum BookingStatus {
        PENDING, APPROVED, REJECTED, CANCELLED
    }

    public Booking() {
    }

    public Booking(int bookingId, int userId, int roomId, int attendees, Timestamp startTime,
                   Timestamp endTime, double totalPrice, BookingStatus status,
                   String rejectionReason, Timestamp createdAt) {
        this.bookingId = bookingId;
        this.userId = userId;
        this.roomId = roomId;
        this.attendees = attendees;
        this.startTime = startTime;
        this.endTime = endTime;
        this.totalPrice = totalPrice;
        this.status = status;
        this.rejectionReason = rejectionReason;
        this.createdAt = createdAt;
    }

    public int getBookingId() { return bookingId; }
    public void setBookingId(int bookingId) { this.bookingId = bookingId; }
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public int getRoomId() { return roomId; }
    public void setRoomId(int roomId) { this.roomId = roomId; }
    public int getAttendees() { return attendees; }
    public void setAttendees(int attendees) { this.attendees = attendees; }
    public Timestamp getStartTime() { return startTime; }
    public void setStartTime(Timestamp startTime) { this.startTime = startTime; }
    public Timestamp getEndTime() { return endTime; }
    public void setEndTime(Timestamp endTime) { this.endTime = endTime; }
    public double getTotalPrice() { return totalPrice; }
    public void setTotalPrice(double totalPrice) { this.totalPrice = totalPrice; }
    public BookingStatus getStatus() { return status; }
    public void setStatus(BookingStatus status) { this.status = status; }
    public String getRejectionReason() { return rejectionReason; }
    public void setRejectionReason(String rejectionReason) { this.rejectionReason = rejectionReason; }
    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
    public String getPreparationStatus() { return preparationStatus; }
    public void setPreparationStatus(String preparationStatus) { this.preparationStatus = preparationStatus; }
    public List<BookingEquipment> getEquipments() { return equipments; }
    public void setEquipments(List<BookingEquipment> equipments) { this.equipments = equipments; }
    public List<BookingService> getServices() { return services; }
    public void setServices(List<BookingService> services) { this.services = services; }
    public Feedback getFeedback() { return feedback; }
    public void setFeedback(Feedback feedback) { this.feedback = feedback; }
}
