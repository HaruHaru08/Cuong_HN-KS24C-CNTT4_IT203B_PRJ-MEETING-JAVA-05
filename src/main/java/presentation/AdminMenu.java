package presentation;

import model.Booking;
import model.Equipment;
import model.Feedback;
import model.Room;
import model.Service;
import model.User;
import service.AdminService;
import util.ValidationUtil;

import java.util.List;

public class AdminMenu {
    private final AdminService adminService = new AdminService();
    private User currentUser;

    public void displayMenu(User user) {
        this.currentUser = user;
        while (true) {
            System.out.println("\n---- Menu Quan tri vien (Admin) ----");
            System.out.println("1. Quan ly Phong hop");
            System.out.println("2. Quan ly Thiet bi");
            System.out.println("3. Quan ly Dich vu");
            System.out.println("4. Quan ly Nguoi dung");
            System.out.println("5. Phe duyet dat phong va phan cong");
            System.out.println("6. Xem danh gia sau cuoc hop");
            System.out.println("7. Ho so ca nhan");
            System.out.println("0. Dang xuat");
            int choice = ValidationUtil.getSafeInt("Chon chuc nang: ", 0, 7);

            switch (choice) {
                case 1:
                    manageRooms();
                    break;
                case 2:
                    manageEquipments();
                    break;
                case 3:
                    manageServices();
                    break;
                case 4:
                    manageUsers();
                    break;
                case 5:
                    approveBookings();
                    break;
                case 6:
                    viewMeetingFeedbacks();
                    break;
                case 7:
                    manageProfile();
                    break;
                case 0:
                    return;
                default:
                    break;
            }
        }
    }

    private void manageRooms() {
        while (true) {
            System.out.println("\n---- Quan ly Phong hop ----");
            System.out.println("1. Xem danh sach");
            System.out.println("2. Them phong moi");
            System.out.println("3. Sua thong tin phong");
            System.out.println("4. Xoa phong");
            System.out.println("5. Tim phong theo ten");
            System.out.println("0. Quay lai");
            int choice = ValidationUtil.getSafeInt("Chon: ", 0, 5);

            switch (choice) {
                case 1:
                    showRoomList(adminService.getAllRooms());
                    break;
                case 2:
                    createRoom();
                    break;
                case 3:
                    updateRoom();
                    break;
                case 4:
                    deleteRoom();
                    break;
                case 5:
                    searchRoom();
                    break;
                case 0:
                    return;
                default:
                    break;
            }
        }
    }

    private void createRoom() {
        String name = ValidationUtil.getNonEmptyString("Ten phong: ");
        if (adminService.roomNameExists(name, null)) {
            System.out.println("Loi - Ten phong da ton tai.");
            return;
        }
        String location = ValidationUtil.getNonEmptyString("Vi tri: ");
        int capacity = ValidationUtil.getSafeInt("Suc chua: ", 1, 1000);
        String description = ValidationUtil.getNonEmptyString("Mo ta: ");
        Room room = new Room(0, name, location, capacity, description, Room.RoomStatus.AVAILABLE);
        System.out.println(adminService.addRoom(room) ? "Them phong thanh cong!" : "Them phong that bai.");
    }

    private void updateRoom() {
        showRoomList(adminService.getAllRooms());
        int id = ValidationUtil.getSafeInt("Nhap ID phong can sua: ", 1, 10000);
        Room oldRoom = adminService.getRoomById(id);
        if (oldRoom == null) {
            System.out.println("Loi - Khong tim thay phong.");
            return;
        }

        System.out.printf("Thong tin cu: %s | %s | %d | %s | %s%n",
                oldRoom.getRoomName(), oldRoom.getLocation(), oldRoom.getCapacity(), oldRoom.getDescription(), oldRoom.getStatus());

        String name = ValidationUtil.getOptionalString("Ten moi ", oldRoom.getRoomName());
        if (adminService.roomNameExists(name, id)) {
            System.out.println("Loi - Ten phong da ton tai.");
            return;
        }
        String location = ValidationUtil.getOptionalString("Vi tri moi ", oldRoom.getLocation());
        int capacity = ValidationUtil.getOptionalInt("Suc chua moi ", oldRoom.getCapacity(), 1, 1000);
        String description = ValidationUtil.getOptionalString("Mo ta moi ", oldRoom.getDescription());
        System.out.println("Trang thai: 1. AVAILABLE | 2. MAINTENANCE");
        System.out.println("Hien tai: " + oldRoom.getStatus());
        int defaultStatus = oldRoom.getStatus() == Room.RoomStatus.AVAILABLE ? 1 : 2;
        int statusChoice = ValidationUtil.getOptionalInt("Chon ", defaultStatus, 1, 2);
        Room.RoomStatus status = statusChoice == 1 ? Room.RoomStatus.AVAILABLE : Room.RoomStatus.MAINTENANCE;

        Room room = new Room(id, name, location, capacity, description, status);
        System.out.println(adminService.updateRoom(room) ? "Cap nhat thanh cong!" : "Cap nhat that bai.");
    }

    private void deleteRoom() {
        showRoomList(adminService.getAllRooms());
        int id = ValidationUtil.getSafeInt("Nhap ID phong can xoa: ", 1, 10000);
        Room room = adminService.getRoomById(id);
        if (room == null) {
            System.out.println("Loi - Khong tim thay phong.");
            return;
        }
        if (adminService.roomHasRelatedBookings(id)) {
            System.out.println("Loi - Phong dang co booking lien quan, khong the xoa.");
            return;
        }
        if (!ValidationUtil.getConfirmation("Ban co chac muon xoa phong nay?")) {
            System.out.println("Da huy thao tac.");
            return;
        }
        System.out.println(adminService.deleteRoom(id) ? "Xoa thanh cong!" : "Xoa that bai.");
    }

    private void searchRoom() {
        String keyword = ValidationUtil.getNonEmptyString("Nhap ten phong can tim: ");
        List<Room> rooms = adminService.searchRoomsByName(keyword);
        if (rooms.isEmpty()) {
            System.out.println("Khong tim thay phong phu hop.");
            return;
        }
        showRoomList(rooms);
    }

    private void showRoomList(List<Room> rooms) {
        System.out.printf("%-5s | %-20s | %-15s | %-10s | %-15s%n", "ID", "Ten", "Vi tri", "Suc chua", "Trang thai");
        rooms.forEach(r -> System.out.printf("%-5d | %-20s | %-15s | %-10d | %-15s%n",
                r.getRoomId(), r.getRoomName(), r.getLocation(), r.getCapacity(), r.getStatus()));
    }

    private void manageEquipments() {
        while (true) {
            System.out.println("\n---- Quan ly Thiet bi ----");
            System.out.println("1. Xem danh sach");
            System.out.println("2. Them thiet bi moi");
            System.out.println("3. Sua thiet bi");
            System.out.println("4. Xoa thiet bi");
            System.out.println("5. Cap nhat so luong kha dung");
            System.out.println("0. Quay lai");
            int choice = ValidationUtil.getSafeInt("Chon: ", 0, 5);

            switch (choice) {
                case 1:
                    showEquipmentList();
                    break;
                case 2:
                    createEquipment();
                    break;
                case 3:
                    updateEquipment();
                    break;
                case 4:
                    deleteEquipment();
                    break;
                case 5:
                    updateAvailableQuantity();
                    break;
                case 0:
                    return;
                default:
                    break;
            }
        }
    }

    private void showEquipmentList() {
        System.out.printf("%-5s | %-20s | %-8s | %-8s | %-10s%n", "ID", "Ten", "Tong", "Kha dung", "Trang thai");
        adminService.getAllEquipments().forEach(e -> System.out.printf("%-5d | %-20s | %-8d | %-8d | %-10s%n",
                e.getEquipmentId(), e.getEquipmentName(), e.getTotalQuantity(), e.getAvailableQuantity(), e.getStatus()));
    }

    private void createEquipment() {
        String name = ValidationUtil.getNonEmptyString("Ten thiet bi: ");
        if (adminService.equipmentNameExists(name, null)) {
            System.out.println("Loi - Ten thiet bi da ton tai.");
            return;
        }
        int total = ValidationUtil.getSafeInt("Tong so luong: ", 1, 1000);
        Equipment equipment = new Equipment(0, name, total, total, Equipment.EquipmentStatus.GOOD);
        System.out.println(adminService.addEquipment(equipment) ? "Them thanh cong!" : "Them that bai.");
    }

    private void updateEquipment() {
        showEquipmentList();
        int id = ValidationUtil.getSafeInt("Nhap ID thiet bi can sua: ", 1, 10000);
        Equipment old = adminService.getEquipmentById(id);
        if (old == null) {
            System.out.println("Loi - Khong tim thay thiet bi.");
            return;
        }
        System.out.printf("Thong tin cu: %s | Tong=%d | Kha dung=%d | %s%n",
                old.getEquipmentName(), old.getTotalQuantity(), old.getAvailableQuantity(), old.getStatus());
        String name = ValidationUtil.getOptionalString("Ten moi ", old.getEquipmentName());
        if (adminService.equipmentNameExists(name, id)) {
            System.out.println("Loi - Ten thiet bi da ton tai.");
            return;
        }
        int total = ValidationUtil.getOptionalInt("Tong so luong moi ", old.getTotalQuantity(), 1, 1000);
        int available = ValidationUtil.getOptionalInt("So luong kha dung moi ", old.getAvailableQuantity(), 0, total);
        System.out.println("Trang thai: 1. GOOD | 2. BROKEN");
        System.out.println("Hien tai: " + old.getStatus());
        int defaultStatus = old.getStatus() == Equipment.EquipmentStatus.GOOD ? 1 : 2;
        int statusChoice = ValidationUtil.getOptionalInt("Chon ", defaultStatus, 1, 2);
        Equipment.EquipmentStatus status = statusChoice == 1 ? Equipment.EquipmentStatus.GOOD : Equipment.EquipmentStatus.BROKEN;

        Equipment equipment = new Equipment(id, name, total, available, status);
        System.out.println(adminService.updateEquipment(equipment) ? "Cap nhat thanh cong!" : "Cap nhat that bai.");
    }

    private void deleteEquipment() {
        showEquipmentList();
        int id = ValidationUtil.getSafeInt("Nhap ID thiet bi can xoa: ", 1, 10000);
        Equipment equipment = adminService.getEquipmentById(id);
        if (equipment == null) {
            System.out.println("Loi - Khong tim thay thiet bi.");
            return;
        }
        if (adminService.equipmentHasRelatedBookings(id)) {
            System.out.println("Loi - Thiet bi da duoc su dung trong booking, khong the xoa.");
            return;
        }
        if (!ValidationUtil.getConfirmation("Ban co chac muon xoa thiet bi nay?")) {
            System.out.println("Da huy thao tac.");
            return;
        }
        System.out.println(adminService.deleteEquipment(id) ? "Xoa thanh cong!" : "Xoa that bai.");
    }

    private void updateAvailableQuantity() {
        showEquipmentList();
        int id = ValidationUtil.getSafeInt("ID thiet bi: ", 1, 10000);
        Equipment equipment = adminService.getEquipmentById(id);
        if (equipment == null) {
            System.out.println("Loi - Khong tim thay thiet bi.");
            return;
        }
        int qty = ValidationUtil.getOptionalInt("So luong kha dung moi ", equipment.getAvailableQuantity(), 0, equipment.getTotalQuantity());
        System.out.println(adminService.updateAvailableQuantity(id, qty) ? "Cap nhat thanh cong!" : "Cap nhat that bai.");
    }

    private void manageServices() {
        while (true) {
            System.out.println("\n---- Quan ly Dich vu ----");
            System.out.println("1. Xem danh sach");
            System.out.println("2. Them dich vu moi");
            System.out.println("3. Sua dich vu");
            System.out.println("4. Xoa dich vu");
            System.out.println("0. Quay lai");
            int choice = ValidationUtil.getSafeInt("Chon: ", 0, 4);

            switch (choice) {
                case 1:
                    showServiceList();
                    break;
                case 2:
                    createService();
                    break;
                case 3:
                    updateService();
                    break;
                case 4:
                    deleteService();
                    break;
                case 0:
                    return;
                default:
                    break;
            }
        }
    }

    private void showServiceList() {
        System.out.printf("%-5s | %-20s | %-10s | %-10s%n", "ID", "Ten", "Gia", "DVT");
        adminService.getAllServices().forEach(s -> System.out.printf("%-5d | %-20s | %-10.2f | %-10s%n",
                s.getServiceId(), s.getServiceName(), s.getPrice(), s.getUnit()));
    }

    private void createService() {
        String name = ValidationUtil.getNonEmptyString("Ten dich vu: ");
        if (adminService.serviceNameExists(name, null)) {
            System.out.println("Loi - Ten dich vu da ton tai.");
            return;
        }
        double price = ValidationUtil.getSafeDouble("Gia: ", 0);
        String unit = ValidationUtil.getNonEmptyString("Don vi tinh: ");
        System.out.println(adminService.addService(new Service(0, name, price, unit)) ? "Them thanh cong!" : "Them that bai.");
    }

    private void updateService() {
        showServiceList();
        int id = ValidationUtil.getSafeInt("Nhap ID dich vu can sua: ", 1, 10000);
        Service old = adminService.getServiceById(id);
        if (old == null) {
            System.out.println("Loi - Khong tim thay dich vu.");
            return;
        }
        System.out.printf("Thong tin cu: %s | %.2f | %s%n", old.getServiceName(), old.getPrice(), old.getUnit());
        String name = ValidationUtil.getOptionalString("Ten moi ", old.getServiceName());
        if (adminService.serviceNameExists(name, id)) {
            System.out.println("Loi - Ten dich vu da ton tai.");
            return;
        }
        double price = ValidationUtil.getOptionalDouble("Gia moi ", old.getPrice(), 0);
        String unit = ValidationUtil.getOptionalString("Don vi tinh moi ", old.getUnit());
        System.out.println(adminService.updateService(new Service(id, name, price, unit)) ? "Cap nhat thanh cong!" : "Cap nhat that bai.");
    }

    private void deleteService() {
        showServiceList();
        int id = ValidationUtil.getSafeInt("Nhap ID dich vu can xoa: ", 1, 10000);
        Service service = adminService.getServiceById(id);
        if (service == null) {
            System.out.println("Loi - Khong tim thay dich vu.");
            return;
        }
        if (adminService.serviceHasRelatedBookings(id)) {
            System.out.println("Loi - Dich vu da duoc su dung trong booking, khong the xoa.");
            return;
        }
        if (!ValidationUtil.getConfirmation("Ban co chac muon xoa dich vu nay?")) {
            System.out.println("Da huy thao tac.");
            return;
        }
        System.out.println(adminService.deleteService(id) ? "Xoa thanh cong!" : "Xoa that bai.");
    }

    private void manageUsers() {
        System.out.println("\n---- Quan ly Nguoi dung ----");
        System.out.println("1. Xem danh sach");
        System.out.println("2. Tao tai khoan Staff (ADMIN/SUPPORT)");
        int choice = ValidationUtil.getSafeInt("Chon: ", 1, 2);

        if (choice == 1) {
            adminService.getAllUsers().forEach(u ->
                    System.out.printf("%-15s | %-10s%n", u.getUsername(), u.getRole()));
            return;
        }

        String username = ValidationUtil.getValidUsername("Username: ");
        String password = ValidationUtil.getPasswordInput("Password: ");
        String fullName = ValidationUtil.getNonEmptyString("Ho va Ten: ");
        String email = ValidationUtil.getValidEmail("Email: ");
        String phone = ValidationUtil.getValidPhone("So dien thoai: ");
        String department = ValidationUtil.getNonEmptyString("Phong ban: ");
        System.out.println("1. ADMIN | 2. SUPPORT");
        int roleChoice = ValidationUtil.getSafeInt("Chon role: ", 1, 2);
        User.UserRole role = roleChoice == 1 ? User.UserRole.ADMIN : User.UserRole.SUPPORT;

        User user = new User();
        user.setUsername(username);
        user.setPassword(password);
        user.setFullName(fullName);
        user.setEmail(email);
        user.setPhone(phone);
        user.setDepartment(department);
        user.setRole(role);
        System.out.println(adminService.createNewUser(user) ? "Tao tai khoan thanh cong!" : "Tao tai khoan that bai.");
    }

    private void approveBookings() {
        System.out.println("\n---- Danh sach yeu cau PENDING ----");
        List<Booking> list = adminService.getPendingBookings();
        if (list.isEmpty()) {
            System.out.println("Khong co yeu cau nao dang cho.");
            return;
        }

        System.out.printf("%-5s | %-10s | %-10s | %-20s%n", "ID", "RoomID", "UserID", "Bat dau");
        list.forEach(b -> System.out.printf("%-5d | %-10d | %-10d | %-20s%n",
                b.getBookingId(), b.getRoomId(), b.getUserId(), b.getStartTime()));

        int id = ValidationUtil.getSafeInt("Nhap ID booking de xu ly (0 de huy): ", 0, 10000);
        if (id == 0) {
            return;
        }

        System.out.println("1. PHE DUYET (APPROVED) | 2. TU CHOI (REJECTED)");
        int choice = ValidationUtil.getSafeInt("Chon: ", 1, 2);

        if (choice == 1) {
            System.out.println("\n---- Danh sach nhan vien SUPPORT ----");
            List<User> staff = adminService.getAllUsers().stream()
                    .filter(u -> u.getRole() == User.UserRole.SUPPORT)
                    .toList();
            staff.forEach(s -> System.out.println(s.getUserId() + ". " + s.getFullName()));

            int supportId = ValidationUtil.getSafeInt("Nhap ID support phan cong: ", 1, 10000);
            if (adminService.approveBooking(id, supportId)) {
                System.out.println("Da phe duyet va phan cong thanh cong!");
            } else {
                System.out.println("Phe duyet that bai. Co the phong da xung dot voi lich APPROVED khac.");
            }
        } else {
            String reason = ValidationUtil.getNonEmptyString("Nhap ly do tu choi: ");
            if (adminService.rejectBooking(id, reason)) {
                System.out.println("Da tu choi yeu cau.");
            } else {
                System.out.println("Tu choi that bai.");
            }
        }
    }

    private void manageProfile() {
        User fresh = adminService.getUserById(currentUser.getUserId());
        if (fresh == null) {
            System.out.println("Loi - Khong tai duoc ho so.");
            return;
        }
        System.out.printf("Username: %s%nHo ten: %s%nEmail: %s%nSo dien thoai: %s%nPhong ban: %s%nRole: %s%n",
                fresh.getUsername(), fresh.getFullName(), fresh.getEmail(), fresh.getPhone(), fresh.getDepartment(), fresh.getRole());
        if (!ValidationUtil.getConfirmation("Ban co muon cap nhat ho so?")) {
            return;
        }
        fresh.setFullName(ValidationUtil.getOptionalString("Ho va Ten moi ", fresh.getFullName()));
        fresh.setEmail(ValidationUtil.getOptionalValidEmail("Email moi ", fresh.getEmail()));
        fresh.setPhone(ValidationUtil.getOptionalValidPhone("So dien thoai moi ", fresh.getPhone()));
        fresh.setDepartment(ValidationUtil.getOptionalString("Phong ban moi ", fresh.getDepartment()));
        if (adminService.updateUserProfile(fresh)) {
            currentUser = fresh;
            System.out.println("Cap nhat ho so thanh cong!");
        } else {
            System.out.println("Cap nhat ho so that bai.");
        }
    }

    private void viewMeetingFeedbacks() {
        System.out.println("\n---- Danh sach danh gia sau cuoc hop ----");
        List<Feedback> feedbacks = adminService.getAllFeedbacks();
        if (feedbacks.isEmpty()) {
            System.out.println("Chua co danh gia nao.");
            return;
        }

        System.out.printf("%-5s | %-10s | %-8s | %-19s | %-40s%n", "ID", "Booking", "So sao", "Thoi gian", "Nhan xet");
        feedbacks.forEach(f -> System.out.printf("%-5d | %-10d | %-8d | %-19s | %-40s%n",
                f.getFeedbackId(),
                f.getBookingId(),
                f.getRating(),
                f.getCreatedAt(),
                f.getComment() == null ? "" : f.getComment()));
    }
}
