package presentation;

import dao.IRoomDAO;
import dao.RoomDAO;
import model.Booking;
import model.BookingEquipment;
import model.Feedback;
import model.Room;
import model.User;
import service.AdminService;
import service.BookingService;
import util.ValidationUtil;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class EmployeeMenu {
    private final BookingService bookingService = new BookingService();
    private final AdminService adminService = new AdminService();
    private final IRoomDAO roomDAO = new RoomDAO();
    private User currentUser;

    public void displayMenu(User user) {
        this.currentUser = user;
        while (true) {
            System.out.println("\n---- Menu Nhan vien (Employee) ----");
            System.out.println("1. Tim phong trong theo thoi gian");
            System.out.println("2. Dat lich hop moi");
            System.out.println("3. Xem lich hop cua toi va trang thai chuan bi");
            System.out.println("4. Huy lich hop (PENDING)");
            System.out.println("5. Danh gia chat luong sau cuoc hop");
            System.out.println("6. Ho so ca nhan");
            System.out.println("0. Dang xuat");
            int choice = ValidationUtil.getSafeInt("Chon chuc nang: ", 0, 6);

            switch (choice) {
                case 1:
                    showAvailableRoomsByTime();
                    break;
                case 2:
                    createNewBooking();
                    break;
                case 3:
                    viewMyBookings();
                    break;
                case 4:
                    cancelBooking();
                    break;
                case 5:
                    submitMeetingFeedback();
                    break;
                case 6:
                    manageProfile();
                    break;
                case 0:
                    return;
                default:
                    break;
            }
        }
    }

    private void showAvailableRoomsByTime() {
        System.out.println("\n---- Tim phong hop trong ----");
        Timestamp start = ValidationUtil.getValidTimestamp("Bat dau (yyyy-mm-dd hh:mm:ss): ");
        Timestamp end = ValidationUtil.getValidTimestamp("Ket thuc (yyyy-mm-dd hh:mm:ss): ");

        List<Room> rooms = roomDAO.getAvailableRooms(start, end);
        if (rooms.isEmpty()) {
            System.out.println("Khong co phong nao trong.");
            return;
        }
        printRoomTable(rooms);
    }

    private void printRoomTable(List<Room> rooms) {
        System.out.println("+------+-----------------+-----------------+----------+");
        System.out.println("| ID   | Ten Phong       | Vi tri          | Suc chua |");
        System.out.println("+------+-----------------+-----------------+----------+");
        for (Room r : rooms) {
            System.out.printf("| %-4d | %-15s | %-15s | %-8d |%n",
                    r.getRoomId(), r.getRoomName(), r.getLocation(), r.getCapacity());
        }
        System.out.println("+------+-----------------+-----------------+----------+");
    }

    private void createNewBooking() {
        System.out.println("\n---- Dat lich hop moi ----");
        int roomId = ValidationUtil.getSafeInt("ID phong: ", 1, 10000);
        int attendees = ValidationUtil.getSafeInt("So nguoi tham gia: ", 1, 1000);
        Timestamp start = ValidationUtil.getValidTimestamp("Bat dau: ");
        Timestamp end = ValidationUtil.getValidTimestamp("Ket thuc: ");

        Booking booking = new Booking();
        booking.setUserId(currentUser.getUserId());
        booking.setRoomId(roomId);
        booking.setAttendees(attendees);
        booking.setStartTime(start);
        booking.setEndTime(end);

        List<BookingEquipment> selectedEquips = new ArrayList<>();
        if (ValidationUtil.getConfirmation("Muon thiet bi?")) {
            adminService.getAllEquipments().forEach(e ->
                    System.out.println(e.getEquipmentId() + ". " + e.getEquipmentName() + " (Con: " + e.getAvailableQuantity() + ")"));
            int equipmentId = ValidationUtil.getSafeInt("ID thiet bi (0-dung): ", 0, 10000);
            if (equipmentId != 0) {
                int qty = ValidationUtil.getSafeInt("So luong: ", 1, 100);
                selectedEquips.add(new BookingEquipment(0, equipmentId, qty));
            }
        }
        booking.setEquipments(selectedEquips);

        List<model.BookingService> selectedServices = new ArrayList<>();
        if (ValidationUtil.getConfirmation("Yeu cau dich vu?")) {
            adminService.getAllServices().forEach(s ->
                    System.out.println(s.getServiceId() + ". " + s.getServiceName() + " (" + s.getPrice() + ")"));
            int serviceId = ValidationUtil.getSafeInt("ID dich vu (0-dung): ", 0, 10000);
            if (serviceId != 0) {
                int qty = ValidationUtil.getSafeInt("So luong: ", 1, 100);
                selectedServices.add(new model.BookingService(0, serviceId, qty));
            }
        }
        booking.setServices(selectedServices);

        System.out.println(bookingService.requestBooking(booking));
    }

    private void viewMyBookings() {
        List<Booking> list = bookingService.getMyBookings(currentUser.getUserId());
        System.out.println("+------+---------+---------------------------+---------------------------+--------------+-------------+-----------+");
        System.out.println("| ID   | Phong   | Bat dau                   | Ket thuc                  | Booking      | Chuan bi    | Danh gia  |");
        System.out.println("+------+---------+---------------------------+---------------------------+--------------+-------------+-----------+");
        for (Booking b : list) {
            String prepStatus = b.getPreparationStatus() == null ? "N/A" : b.getPreparationStatus();
            String feedbackStatus = b.getFeedback() == null ? "Chua co" : (b.getFeedback().getRating() + "/5");
            System.out.printf("| %-4d | %-7d | %-25s | %-25s | %-12s | %-11s | %-9s |%n",
                    b.getBookingId(), b.getRoomId(), b.getStartTime(), b.getEndTime(), b.getStatus(), prepStatus, feedbackStatus);
        }
        System.out.println("+------+---------+---------------------------+---------------------------+--------------+-------------+-----------+");
    }

    private void submitMeetingFeedback() {
        System.out.println("\n---- Danh gia chat luong sau cuoc hop ----");
        List<Booking> bookings = bookingService.getMyBookings(currentUser.getUserId()).stream()
                .filter(b -> b.getStatus() == Booking.BookingStatus.APPROVED)
                .filter(b -> b.getEndTime() != null && b.getEndTime().before(new Timestamp(System.currentTimeMillis())))
                .toList();

        if (bookings.isEmpty()) {
            System.out.println("Khong co cuoc hop nao da ket thuc de danh gia.");
            return;
        }

        System.out.printf("%-5s | %-7s | %-20s | %-20s | %-10s%n", "ID", "Phong", "Bat dau", "Ket thuc", "Danh gia");
        bookings.forEach(b -> System.out.printf("%-5d | %-7d | %-20s | %-20s | %-10s%n",
                b.getBookingId(),
                b.getRoomId(),
                b.getStartTime(),
                b.getEndTime(),
                b.getFeedback() == null ? "Chua co" : (b.getFeedback().getRating() + "/5")));

        int bookingId = ValidationUtil.getSafeInt("Nhap ID booking can danh gia: ", 1, 10000);
        int rating = ValidationUtil.getSafeInt("Cham diem (1-5 sao): ", 1, 5);
        String comment = ValidationUtil.getOptionalString("Nhan xet ", "");

        Feedback feedback = new Feedback();
        feedback.setBookingId(bookingId);
        feedback.setRating(rating);
        feedback.setComment(comment);

        System.out.println(bookingService.submitFeedback(feedback, currentUser.getUserId()));
    }

    private void cancelBooking() {
        int id = ValidationUtil.getSafeInt("Nhap ID can huy: ", 1, 10000);
        if (!ValidationUtil.getConfirmation("Ban co chac muon huy booking nay?")) {
            System.out.println("Da huy thao tac.");
            return;
        }
        if (bookingService.cancelMyBooking(id, currentUser.getUserId())) {
            System.out.println("Huy thanh cong!");
        } else {
            System.out.println("Loi: Khong the huy.");
        }
    }

    private void manageProfile() {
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
            currentUser = fresh;
            System.out.println("Cap nhat ho so thanh cong!");
        } else {
            System.out.println("Cap nhat ho so that bai.");
        }
    }
}
