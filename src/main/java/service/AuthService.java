package service;

import dao.UserDAO;
import model.User;
import util.PasswordHash;

public class AuthService {
    private final UserDAO userDAO = new UserDAO();

    public String registerUser(User user) {
        if (userDAO.isExists("username", user.getUsername())) {
            return "Loi - Ten dang nhap da ton tai";
        }
        if (userDAO.isExists("email", user.getEmail())) {
            return "Loi - Email da ton tai";
        }
        if (userDAO.isExists("phone", user.getPhone())) {
            return "Loi - So dien thoai da ton tai";
        }

        user.setPassword(PasswordHash.hashPassword(user.getPassword()));
        if (user.getRole() == null) {
            user.setRole(User.UserRole.EMPLOYEE);
        }

        if (userDAO.register(user)) {
            return "Thanh cong - Dang ky hoan tat!";
        }
        return "Loi - Khong the dang ky do loi he thong";
    }

    public User loginUser(String username, String password) {
        return userDAO.login(username, password);
    }
}
