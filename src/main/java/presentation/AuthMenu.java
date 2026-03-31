package presentation;

import model.User;
import service.AuthService;
import util.ValidationUtil;

public class AuthMenu {
    private final AuthService authService = new AuthService();

    public User displayMenu() {
        while (true) {
            System.out.println("\n---- He thong Quan ly Dat phong hop ----");
            System.out.println("1. Dang nhap");
            System.out.println("2. Dang ky (Danh cho Nhan vien)");
            System.out.println("0. Thoat");
            int choice = ValidationUtil.getSafeInt("Chon chuc nang: ", 0, 2);

            switch (choice) {
                case 1:
                    User user = login();
                    if (user != null) {
                        return user;
                    }
                    break;
                case 2:
                    register();
                    break;
                case 0:
                    System.exit(0);
                    break;
                default:
                    break;
            }
        }
    }

    private User login() {
        String username = ValidationUtil.getValidUsername("Username: ");
        String password = ValidationUtil.getPasswordInput("Password: ");

        User user = authService.loginUser(username, password);
        if (user != null) {
            System.out.println("Dang nhap thanh cong! Chao mung, " + user.getFullName());
            return user;
        }

        System.out.println("Loi - Sai ten dang nhap hoac mat khau.");
        return null;
    }

    private void register() {
        System.out.println("\n---- Dang ky tai khoan Nhan vien ----");
        String username = ValidationUtil.getValidUsername("Username (bat dau bang chu cai): ");
        String password = ValidationUtil.getPasswordInput("Password: ");
        String fullName = ValidationUtil.getNonEmptyString("Ho va Ten: ");
        String email = ValidationUtil.getValidEmail("Email: ");
        String phone = ValidationUtil.getValidPhone("So dien thoai: ");
        String department = ValidationUtil.getNonEmptyString("Phong ban: ");

        User user = new User();
        user.setUsername(username);
        user.setPassword(password);
        user.setFullName(fullName);
        user.setEmail(email);
        user.setPhone(phone);
        user.setDepartment(department);
        user.setRole(User.UserRole.EMPLOYEE);

        String result = authService.registerUser(user);
        System.out.println(result);
    }
}
