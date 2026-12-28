package com.apartmentrentalsystem.main.service;

import com.apartmentrentalsystem.main.model.User;
import java.util.List;

public interface UserService {
    boolean addUser(User user);
    User getUserById(int userId);
    User getUserByEmail(String email);
    List<User> getAllUsers();
    boolean updateUser(User user);
    boolean deleteUser(int userId);
    boolean login(String email, String password);
    User authenticate(String email, String password);
}
