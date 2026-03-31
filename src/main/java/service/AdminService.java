package service;

import dao.BookingDAO;
import dao.EquipmentDAO;
import dao.IBookingDAO;
import dao.IEquipmentDAO;
import dao.IRoomDAO;
import dao.IServiceDAO;
import dao.IUserDAO;
import dao.RoomDAO;
import dao.ServiceDAO;
import dao.UserDAO;
import model.Booking;
import model.Equipment;
import model.Feedback;
import model.Room;
import model.Service;
import model.User;

import java.util.List;

public class AdminService {
    private final IRoomDAO roomDAO = new RoomDAO();
    private final IEquipmentDAO equipmentDAO = new EquipmentDAO();
    private final IUserDAO userDAO = new UserDAO();
    private final IServiceDAO serviceDAO = new ServiceDAO();
    private final IBookingDAO bookingDAO = new BookingDAO();
    public List<Room> getAllRooms() { return roomDAO.getAllRooms(); }
    public Room getRoomById(int roomId) { return roomDAO.getRoomById(roomId); }
    public boolean addRoom(Room room) { return roomDAO.addRoom(room); }
    public boolean updateRoom(Room room) { return roomDAO.updateRoom(room); }
    public boolean deleteRoom(int roomId) { return roomDAO.deleteRoom(roomId); }
    public List<Room> searchRoomsByName(String keyword) { return roomDAO.searchRoomsByName(keyword); }
    public boolean roomNameExists(String name, Integer excludeId) { return roomDAO.existsByName(name, excludeId); }
    public boolean roomHasRelatedBookings(int roomId) { return roomDAO.hasRelatedBookings(roomId); }
    public List<Equipment> getAllEquipments() { return equipmentDAO.getAllEquipments(); }
    public Equipment getEquipmentById(int id) { return equipmentDAO.getEquipmentById(id); }
    public boolean addEquipment(Equipment e) { return equipmentDAO.addEquipment(e); }
    public boolean updateEquipment(Equipment e) { return equipmentDAO.updateEquipment(e); }
    public boolean updateAvailableQuantity(int id, int qty) { return equipmentDAO.updateAvailableQuantity(id, qty); }
    public boolean deleteEquipment(int id) { return equipmentDAO.deleteEquipment(id); }
    public boolean equipmentNameExists(String name, Integer excludeId) { return equipmentDAO.existsByName(name, excludeId); }
    public boolean equipmentHasRelatedBookings(int id) { return equipmentDAO.hasRelatedBookings(id); }
    public List<Service> getAllServices() { return serviceDAO.getAllServices(); }
    public Service getServiceById(int id) { return serviceDAO.getServiceById(id); }
    public boolean addService(Service s) { return serviceDAO.addService(s); }
    public boolean updateService(Service s) { return serviceDAO.updateService(s); }
    public boolean deleteService(int id) { return serviceDAO.deleteService(id); }
    public boolean serviceNameExists(String name, Integer excludeId) { return serviceDAO.existsByName(name, excludeId); }
    public boolean serviceHasRelatedBookings(int id) { return serviceDAO.hasRelatedBookings(id); }
    public List<User> getAllUsers() { return userDAO.getAllUsers(); }
    public User getUserById(int userId) { return userDAO.getUserById(userId); }
    public boolean updateUserProfile(User user) { return userDAO.updateProfile(user); }
    public boolean createNewUser(User user) {
        user.setPassword(util.PasswordHash.hashPassword(user.getPassword()));
        return userDAO.register(user);
    }
    public List<Booking> getPendingBookings() {
        return bookingDAO.getAllBookings().stream()
                .filter(b -> b.getStatus() == Booking.BookingStatus.PENDING)
                .toList();
    }

    public boolean approveBooking(int bookingId, int staffId) {
        User staff = userDAO.getUserById(staffId);
        if (staff == null || staff.getRole() != User.UserRole.SUPPORT) {
            return false;
        }

        boolean updated = bookingDAO.updateStatus(bookingId, "APPROVED", null);
        if (updated) {
            String sql = "INSERT INTO Booking_Support (booking_id, staff_id, preparation_status) VALUES (?, ?, 'PREPARING')";
            try (java.sql.Connection conn = util.DBContext.getInstance().getConnection();
                 java.sql.PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, bookingId);
                ps.setInt(2, staffId);
                ps.executeUpdate();
                return true;
            } catch (Exception e) {
                bookingDAO.updateStatus(bookingId, "PENDING", null);
                e.printStackTrace();
            }
        }
        return false;
    }

    public boolean rejectBooking(int bookingId, String reason) {
        return bookingDAO.updateStatus(bookingId, "REJECTED", reason);
    }

    public List<Feedback> getAllFeedbacks() {
        return bookingDAO.getAllFeedbacks();
    }
}

