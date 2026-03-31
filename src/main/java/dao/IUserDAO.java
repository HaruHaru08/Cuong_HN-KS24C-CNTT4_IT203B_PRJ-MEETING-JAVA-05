package dao;

import model.User;

import java.util.List;

public interface IUserDAO {
    boolean register(User user);
    User login(String username, String password);
    boolean isExists(String column, String value);
    List<User> getAllUsers();
    User getUserById(int userId);
    boolean updateProfile(User user);
}
