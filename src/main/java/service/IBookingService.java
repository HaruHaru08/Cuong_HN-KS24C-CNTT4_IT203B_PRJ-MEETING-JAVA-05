package service;

import model.Booking;
import model.Feedback;

import java.util.List;

public interface IBookingService {
    String requestBooking(Booking booking);
    List<Booking> getMyBookings(int userId);
    boolean cancelMyBooking(int bookingId, int userId);
    String submitFeedback(Feedback feedback, int userId);
    List<Feedback> getAllFeedbacks();
}
