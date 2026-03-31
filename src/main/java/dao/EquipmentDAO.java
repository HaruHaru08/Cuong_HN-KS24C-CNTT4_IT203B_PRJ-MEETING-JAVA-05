package dao;

import model.Equipment;
import util.DBContext;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class EquipmentDAO implements IEquipmentDAO {

    @Override
    public boolean addEquipment(Equipment e) {
        String sql = "INSERT INTO Equipments (equipment_name, total_quantity, available_quantity, status) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBContext.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, e.getEquipmentName());
            ps.setInt(2, e.getTotalQuantity());
            ps.setInt(3, e.getAvailableQuantity());
            ps.setString(4, e.getStatus().name());
            return ps.executeUpdate() > 0;
        } catch (Exception ex) {
            ex.printStackTrace();
            return false;
        }
    }

    @Override
    public List<Equipment> getAllEquipments() {
        List<Equipment> list = new ArrayList<>();
        String sql = "SELECT * FROM Equipments ORDER BY equipment_name";
        try (Connection conn = DBContext.getInstance().getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapEquipment(rs));
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return list;
    }

    @Override
    public Equipment getEquipmentById(int id) {
        String sql = "SELECT * FROM Equipments WHERE equipment_id = ?";
        try (Connection conn = DBContext.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return mapEquipment(rs);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return null;
    }

    @Override
    public boolean existsByName(String name, Integer excludeId) {
        String sql = excludeId == null
                ? "SELECT COUNT(*) FROM Equipments WHERE equipment_name = ?"
                : "SELECT COUNT(*) FROM Equipments WHERE equipment_name = ? AND equipment_id <> ?";
        try (Connection conn = DBContext.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            if (excludeId != null) {
                ps.setInt(2, excludeId);
            }
            ResultSet rs = ps.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        } catch (Exception ex) {
            ex.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean hasRelatedBookings(int id) {
        String sql = "SELECT COUNT(*) FROM Booking_Equipment WHERE equipment_id = ?";
        try (Connection conn = DBContext.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        } catch (Exception ex) {
            ex.printStackTrace();
            return true;
        }
    }

    @Override
    public boolean updateEquipment(Equipment e) {
        String sql = "UPDATE Equipments SET equipment_name = ?, total_quantity = ?, available_quantity = ?, status = ? WHERE equipment_id = ?";
        try (Connection conn = DBContext.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, e.getEquipmentName());
            ps.setInt(2, e.getTotalQuantity());
            ps.setInt(3, e.getAvailableQuantity());
            ps.setString(4, e.getStatus().name());
            ps.setInt(5, e.getEquipmentId());
            return ps.executeUpdate() > 0;
        } catch (Exception ex) {
            ex.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean updateAvailableQuantity(int id, int qty) {
        String sql = "UPDATE Equipments SET available_quantity = ? WHERE equipment_id = ?";
        try (Connection conn = DBContext.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, qty);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (Exception ex) {
            ex.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean deleteEquipment(int id) {
        String sql = "DELETE FROM Equipments WHERE equipment_id = ?";
        try (Connection conn = DBContext.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (Exception ex) {
            ex.printStackTrace();
            return false;
        }
    }

    private Equipment mapEquipment(ResultSet rs) throws Exception {
        return new Equipment(
                rs.getInt("equipment_id"),
                rs.getString("equipment_name"),
                rs.getInt("total_quantity"),
                rs.getInt("available_quantity"),
                Equipment.EquipmentStatus.valueOf(rs.getString("status"))
        );
    }
}
