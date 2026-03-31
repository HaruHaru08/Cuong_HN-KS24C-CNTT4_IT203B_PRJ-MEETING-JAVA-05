package service;

import dao.BookingDAO;
import dao.EquipmentDAO;
import dao.IBookingDAO;
import dao.IEquipmentDAO;
import dao.IRoomDAO;
import dao.RoomDAO;
import model.Booking;
import model.BookingEquipment;
import model.Equipment;
import model.Feedback;
import model.Room;

import java.sql.Timestamp;
import java.util.List;

public class BookingService implements IBookingService {
    private final IBookingDAO bookingDAO = new BookingDAO();
    private final IEquipmentDAO equipmentDAO = new EquipmentDAO();
    private final IRoomDAO roomDAO = new RoomDAO();

    @Override
    public String requestBooking(Booking booking) {
        Timestamp now = new Timestamp(System.currentTimeMillis());
        if (booking.getStartTime().before(now)) {
            return "Loi - Khong the dat lich cho qua khu";
        }
        if (!booking.getEndTime().after(booking.getStartTime())) {
            return "Loi - Thoi gian ket thuc phai sau bat dau";
        }

        Room room = roomDAO.getRoomById(booking.getRoomId());
        if (room == null) {
            return "Loi - Khong tim thay phong hop";
        }
        if (booking.getAttendees() > room.getCapacity()) {
            return "Loi - Suc chua phong (max " + room.getCapacity() + ") khong du cho " + booking.getAttendees() + " nguoi";
        }

        if (bookingDAO.isRoomOccupied(booking.getRoomId(), booking.getStartTime(), booking.getEndTime())) {
            return "Loi - Phong hop da co nguoi dat trong khung gio nay";
        }
        if (booking.getEquipments() != null) {
            for (BookingEquipment be : booking.getEquipments()) {
                Equipment equipment = equipmentDAO.getEquipmentById(be.getEquipmentId());
                if (equipment == null) {
                    return "Loi - Khong tim thay thiet bi ID: " + be.getEquipmentId();
                }
                if (be.getQuantity() > equipment.getAvailableQuantity()) {
                    return "Loi - Thiet bi '" + equipment.getEquipmentName() + "' chi con trong " + equipment.getAvailableQuantity();
                }
            }
        }

        if (bookingDAO.createBooking(booking)) {
            return "Thanh cong - Yeu cau dang cho duyet!";
        }
        return "Loi - Khong the luu yeu cau dat phong";
    }

    @Override
    public List<Booking> getMyBookings(int userId) {
        return bookingDAO.getBookingsByUserId(userId);
    }

    @Override
    public boolean cancelMyBooking(int bookingId, int userId) {
        return bookingDAO.cancelBooking(bookingId, userId);
    }

    @Override
    public String submitFeedback(Feedback feedback, int userId) {
        if (feedback.getRating() < 1 || feedback.getRating() > 5) {
            return "Loi - So sao danh gia phai tu 1 den 5";
        }

        Booking booking = bookingDAO.getBookingById(feedback.getBookingId());
        if (booking == null || booking.getUserId() != userId) {
            return "Loi - Khong tim thay cuoc hop cua ban";
        }
        if (booking.getStatus() != Booking.BookingStatus.APPROVED) {
            return "Loi - Chi duoc danh gia cuoc hop da duoc phe duyet";
        }
        if (booking.getEndTime() == null || !booking.getEndTime().before(new Timestamp(System.currentTimeMillis()))) {
            return "Loi - Chi duoc danh gia sau khi cuoc hop da ket thuc";
        }
        if (bookingDAO.hasFeedback(feedback.getBookingId())) {
            return "Loi - Cuoc hop nay da duoc danh gia";
        }

        return bookingDAO.addFeedback(feedback)
                ? "Thanh cong - Da ghi nhan danh gia cua ban"
                : "Loi - Khong the luu danh gia";
    }

    @Override
    public List<Feedback> getAllFeedbacks() {
        return bookingDAO.getAllFeedbacks();
    }
}

