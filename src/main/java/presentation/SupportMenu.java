package presentation;

import model.User;
import service.AdminService;
import util.ValidationUtil;

public class SupportMenu {
    private final AdminService adminService = new AdminService();

    public void displayMenu(User user) {
        while (true) {
            System.out.println("\n---- Menu Nhan vien Ho tro (Support) ----");
            System.out.println("1. Xem danh sach cuoc hop duoc phan cong");
            System.out.println("2. Cap nhat trang thai chuan bi phong");
            System.out.println("3. Ho so ca nhan");
            System.out.println("0. Dang xuat");
            int choice = ValidationUtil.getSafeInt("Chon chuc nang: ", 0, 3);

            switch (choice) {
                case 1:
                    viewAssignedBookings(user.getUserId());
                    break;
                case 2:
                    updatePreparationStatus(user.getUserId());
                    break;
                case 3:
                    manageProfile(user);
                    break;
                case 0:
                    return;
                default:
                    break;
            }
        }
    }

    private void viewAssignedBookings(int staffId) {
        System.out.println("\n---- Danh sach phan cong cho ban ----");
        String sql = "SELECT bs.*, b.start_time, r.room_name FROM Booking_Support bs " +
                "JOIN Bookings b ON bs.booking_id = b.booking_id " +
                "JOIN Rooms r ON b.room_id = r.room_id " +
                "WHERE bs.staff_id = ? AND DATE(b.start_time) >= CURDATE() " +
                "AND (bs.preparation_status IS NULL OR bs.preparation_status <> 'READY') " +
                "ORDER BY b.start_time";
        try (java.sql.Connection conn = util.DBContext.getInstance().getConnection();
             java.sql.PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, staffId);
            java.sql.ResultSet rs = ps.executeQuery();
            System.out.printf("%-5s | %-15s | %-20s | %-15s%n", "ID", "Phong", "Thoi gian", "Trang thai");
            while (rs.next()) {
                System.out.printf("%-5d | %-15s | %-20s | %-15s%n",
                        rs.getInt("support_id"),
                        rs.getString("room_name"),
                        rs.getTimestamp("start_time"),
                        rs.getString("preparation_status"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void updatePreparationStatus(int staffId) {
        viewAssignedBookings(staffId);
        int id = ValidationUtil.getSafeInt("Nhap ID support can cap nhat (0 de huy): ", 0, 10000);
        if (id == 0) {
            return;
        }

        System.out.println("Chon trang thai: 1. PREPARING | 2. READY | 3. ISSUE");
        int choice = ValidationUtil.getSafeInt("Chon: ", 1, 3);
        String status = choice == 1 ? "PREPARING" : (choice == 2 ? "READY" : "ISSUE");
        String note = ValidationUtil.getNonEmptyString("Nhap ghi chu (note): ");

        String sql = "UPDATE Booking_Support SET preparation_status = ?, note = ? " +
                "WHERE support_id = ? AND staff_id = ?";
        try (java.sql.Connection conn = util.DBContext.getInstance().getConnection();
             java.sql.PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setString(2, note);
            ps.setInt(3, id);
            ps.setInt(4, staffId);
            if (ps.executeUpdate() > 0) {
                System.out.println("Cap nhat thanh cong!");
            } else {
                System.out.println("Cap nhat that bai.");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void manageProfile(User currentUser) {
        User fresh = adminService.getUserById(currentUser.getUserId());
        if (fresh == null) {
            System.out.println("Loi - Khong tai duoc ho so.");
            return;
        }
        System.out.printf("Username: %s%nHo ten: %s%nEmail: %s%nSo dien thoai: %s%nPhong ban: %s%n",
                fresh.getUsername(), fresh.getFullName(), fresh.getEmail(), fresh.getPhone(), fresh.getDepartment());
        if (!ValidationUtil.getConfirmation("Ban co muon cap nhat ho so?")) {
            return;
        }
        fresh.setFullName(ValidationUtil.getOptionalString("Ho va Ten moi ", fresh.getFullName()));
        fresh.setEmail(ValidationUtil.getOptionalValidEmail("Email moi ", fresh.getEmail()));
        fresh.setPhone(ValidationUtil.getOptionalValidPhone("So dien thoai moi ", fresh.getPhone()));
        fresh.setDepartment(ValidationUtil.getOptionalString("Phong ban moi ", fresh.getDepartment()));
        if (adminService.updateUserProfile(fresh)) {
            currentUser.setFullName(fresh.getFullName());
            currentUser.setEmail(fresh.getEmail());
            currentUser.setPhone(fresh.getPhone());
            currentUser.setDepartment(fresh.getDepartment());
            System.out.println("Cap nhat ho so thanh cong!");
        } else {
            System.out.println("Cap nhat ho so that bai.");
        }
    }
}
