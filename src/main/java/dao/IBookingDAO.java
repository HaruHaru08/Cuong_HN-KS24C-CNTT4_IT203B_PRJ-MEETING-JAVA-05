package dao;

import model.Booking;
import model.Feedback;

import java.sql.Timestamp;
import java.util.List;

public interface IBookingDAO {
    boolean createBooking(Booking booking);
    List<Booking> getAllBookings();
    List<Booking> getBookingsByUserId(int userId);
    Booking getBookingById(int bookingId);
    boolean updateStatus(int bookingId, String status, String reason);
    boolean cancelBooking(int bookingId, int userId);
    boolean isRoomOccupied(int roomId, Timestamp start, Timestamp end);
    boolean addFeedback(Feedback feedback);
    boolean hasFeedback(int bookingId);
    List<Feedback> getAllFeedbacks();
}
