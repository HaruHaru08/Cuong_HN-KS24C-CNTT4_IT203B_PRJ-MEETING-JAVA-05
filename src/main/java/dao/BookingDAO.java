package dao;

import model.Booking;
import model.BookingEquipment;
import model.Feedback;
import model.BookingService;
import util.DBContext;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BookingDAO implements IBookingDAO {

    @Override
    public boolean isRoomOccupied(int roomId, Timestamp start, Timestamp end) {
        String sql = "SELECT COUNT(*) FROM Bookings WHERE room_id = ? " +
                     "AND status IN ('PENDING', 'APPROVED') " +
                     "AND start_time < ? AND end_time > ?";
        try (Connection conn = DBContext.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, roomId);
            ps.setTimestamp(2, end);
            ps.setTimestamp(3, start);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1) > 0;
        } catch (Exception e) { e.printStackTrace(); }
        return false;
    }

    @Override
    public boolean createBooking(Booking booking) {
        Connection conn = null;
        try {
            conn = DBContext.getInstance().getConnection();
            conn.setAutoCommit(false);

            String sql = "INSERT INTO Bookings (user_id, room_id, start_time, end_time, total_price, status) VALUES (?, ?, ?, ?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, booking.getUserId());
            ps.setInt(2, booking.getRoomId());
            ps.setTimestamp(3, booking.getStartTime());
            ps.setTimestamp(4, booking.getEndTime());
            ps.setDouble(5, booking.getTotalPrice());
            ps.setString(6, "PENDING");
            ps.executeUpdate();

            int bId = 0;
            try (ResultSet rs = ps.getGeneratedKeys()) { if (rs.next()) bId = rs.getInt(1); }

            if (booking.getEquipments() != null) {
                String sqle = "INSERT INTO Booking_Equipment (booking_id, equipment_id, quantity) VALUES (?, ?, ?)";
                PreparedStatement pse = conn.prepareStatement(sqle);
                for (BookingEquipment be : booking.getEquipments()) {
                    pse.setInt(1, bId); pse.setInt(2, be.getEquipmentId()); pse.setInt(3, be.getQuantity());
                    pse.addBatch();
                }
                pse.executeBatch();
            }

            if (booking.getServices() != null) {
                String sqls = "INSERT INTO Booking_Services (booking_id, service_id, quantity) VALUES (?, ?, ?)";
                PreparedStatement pss = conn.prepareStatement(sqls);
                for (BookingService bs : booking.getServices()) {
                    pss.setInt(1, bId); pss.setInt(2, bs.getServiceId()); pss.setInt(3, bs.getQuantity());
                    pss.addBatch();
                }
                pss.executeBatch();
            }

            conn.commit();
            return true;
        } catch (Exception e) {
            if (conn != null) try { conn.rollback(); } catch (SQLException ex) {}
            e.printStackTrace();
            return false;
        } finally { DBContext.closeConnection(conn); }
    }

    @Override
    public List<Booking> getAllBookings() {
        List<Booking> list = new ArrayList<>();
        String sql = "SELECT b.*, bs.preparation_status, f.feedback_id, f.rating, f.comment, f.created_at AS feedback_created_at FROM Bookings b " +
                     "LEFT JOIN Booking_Support bs ON b.booking_id = bs.booking_id " +
                     "LEFT JOIN feedbacks f ON b.booking_id = f.booking_id " +
                     "ORDER BY b.created_at DESC";
        try (Connection conn = DBContext.getInstance().getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Booking b = mapResultSetToBooking(rs);
                b.setPreparationStatus(rs.getString("preparation_status"));
                list.add(b);
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    @Override
    public List<Booking> getBookingsByUserId(int userId) {
        List<Booking> list = new ArrayList<>();
        String sql = "SELECT b.*, bs.preparation_status, f.feedback_id, f.rating, f.comment, f.created_at AS feedback_created_at FROM Bookings b " +
                     "LEFT JOIN Booking_Support bs ON b.booking_id = bs.booking_id " +
                     "LEFT JOIN feedbacks f ON b.booking_id = f.booking_id " +
                     "WHERE b.user_id = ? ORDER BY b.created_at DESC";
        try (Connection conn = DBContext.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Booking b = mapResultSetToBooking(rs);
                b.setPreparationStatus(rs.getString("preparation_status"));
                list.add(b);
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    @Override
    public Booking getBookingById(int bookingId) {
        String sql = "SELECT b.*, bs.preparation_status, f.feedback_id, f.rating, f.comment, f.created_at AS feedback_created_at FROM Bookings b " +
                     "LEFT JOIN Booking_Support bs ON b.booking_id = bs.booking_id " +
                     "LEFT JOIN feedbacks f ON b.booking_id = f.booking_id " +
                     "WHERE b.booking_id = ?";
        try (Connection conn = DBContext.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, bookingId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Booking b = mapResultSetToBooking(rs);
                b.setPreparationStatus(rs.getString("preparation_status"));
                return b;
            }
        } catch (Exception e) { e.printStackTrace(); }
        return null;
    }

    private Booking mapResultSetToBooking(ResultSet rs) throws SQLException {
        Booking b = new Booking();
        b.setBookingId(rs.getInt("booking_id"));
        b.setUserId(rs.getInt("user_id"));
        b.setRoomId(rs.getInt("room_id"));
        b.setStartTime(rs.getTimestamp("start_time"));
        b.setEndTime(rs.getTimestamp("end_time"));
        b.setTotalPrice(rs.getDouble("total_price"));
        b.setStatus(Booking.BookingStatus.valueOf(rs.getString("status")));
        b.setRejectionReason(rs.getString("rejection_reason"));
        b.setCreatedAt(rs.getTimestamp("created_at"));
        int feedbackId = rs.getInt("feedback_id");
        if (!rs.wasNull()) {
            Feedback feedback = new Feedback();
            feedback.setFeedbackId(feedbackId);
            feedback.setBookingId(b.getBookingId());
            feedback.setRating(rs.getInt("rating"));
            feedback.setComment(rs.getString("comment"));
            feedback.setCreatedAt(rs.getTimestamp("feedback_created_at"));
            b.setFeedback(feedback);
        }
        return b;
    }

    @Override
    public boolean updateStatus(int bookingId, String status, String reason) {
        String sql = "UPDATE Bookings SET status = ?, rejection_reason = ? WHERE booking_id = ?";
        try (Connection conn = DBContext.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status); ps.setString(2, reason); ps.setInt(3, bookingId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) { e.printStackTrace(); return false; }
    }

    @Override
    public boolean cancelBooking(int bookingId, int userId) {
        String sql = "UPDATE Bookings SET status = 'CANCELLED' WHERE booking_id = ? AND user_id = ? AND status = 'PENDING'";
        try (Connection conn = DBContext.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, bookingId); ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) { e.printStackTrace(); return false; }
    }

    @Override
    public boolean addFeedback(Feedback feedback) {
        String sql = "INSERT INTO feedbacks (booking_id, rating, comment) VALUES (?, ?, ?)";
        try (Connection conn = DBContext.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, feedback.getBookingId());
            ps.setInt(2, feedback.getRating());
            ps.setString(3, feedback.getComment());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean hasFeedback(int bookingId) {
        String sql = "SELECT 1 FROM feedbacks WHERE booking_id = ?";
        try (Connection conn = DBContext.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, bookingId);
            ResultSet rs = ps.executeQuery();
            return rs.next();
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public List<Feedback> getAllFeedbacks() {
        List<Feedback> list = new ArrayList<>();
        String sql = "SELECT feedback_id, booking_id, rating, comment, created_at FROM feedbacks ORDER BY created_at DESC";
        try (Connection conn = DBContext.getInstance().getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Feedback feedback = new Feedback();
                feedback.setFeedbackId(rs.getInt("feedback_id"));
                feedback.setBookingId(rs.getInt("booking_id"));
                feedback.setRating(rs.getInt("rating"));
                feedback.setComment(rs.getString("comment"));
                feedback.setCreatedAt(rs.getTimestamp("created_at"));
                list.add(feedback);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }
}

