package dao;

import model.Service;
import util.DBContext;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ServiceDAO implements IServiceDAO {

    @Override
    public boolean addService(Service s) {
        String sql = "INSERT INTO Services (service_name, price, unit) VALUES (?, ?, ?)";
        try (Connection conn = DBContext.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, s.getServiceName());
            ps.setDouble(2, s.getPrice());
            ps.setString(3, s.getUnit());
            return ps.executeUpdate() > 0;
        } catch (Exception ex) {
            ex.printStackTrace();
            return false;
        }
    }

    @Override
    public List<Service> getAllServices() {
        List<Service> services = new ArrayList<>();
        String sql = "SELECT * FROM Services ORDER BY service_name";
        try (Connection conn = DBContext.getInstance().getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                services.add(mapService(rs));
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return services;
    }

    @Override
    public Service getServiceById(int serviceId) {
        String sql = "SELECT * FROM Services WHERE services_id = ?";
        try (Connection conn = DBContext.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, serviceId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return mapService(rs);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return null;
    }

    @Override
    public boolean existsByName(String name, Integer excludeId) {
        String sql = excludeId == null
                ? "SELECT COUNT(*) FROM Services WHERE service_name = ?"
                : "SELECT COUNT(*) FROM Services WHERE service_name = ? AND services_id <> ?";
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
    public boolean hasRelatedBookings(int serviceId) {
        String sql = "SELECT COUNT(*) FROM Booking_Services WHERE service_id = ?";
        try (Connection conn = DBContext.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, serviceId);
            ResultSet rs = ps.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        } catch (Exception ex) {
            ex.printStackTrace();
            return true;
        }
    }

    @Override
    public boolean updateService(Service s) {
        String sql = "UPDATE Services SET service_name = ?, price = ?, unit = ? WHERE services_id = ?";
        try (Connection conn = DBContext.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, s.getServiceName());
            ps.setDouble(2, s.getPrice());
            ps.setString(3, s.getUnit());
            ps.setInt(4, s.getServiceId());
            return ps.executeUpdate() > 0;
        } catch (Exception ex) {
            ex.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean deleteService(int serviceId) {
        String sql = "DELETE FROM Services WHERE services_id = ?";
        try (Connection conn = DBContext.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, serviceId);
            return ps.executeUpdate() > 0;
        } catch (Exception ex) {
            ex.printStackTrace();
            return false;
        }
    }

    private Service mapService(ResultSet rs) throws Exception {
        return new Service(
                rs.getInt("services_id"),
                rs.getString("service_name"),
                rs.getDouble("price"),
                rs.getString("unit")
        );
    }
}
