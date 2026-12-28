package com.apartmentrentalsystem.main.repository;

import com.apartmentrentalsystem.main.model.User;
import java.util.List;

public interface UserRepository {
    boolean create(User user);
    User findById(int userId);
    User findByEmail(String email);
    List<User> findAll();
    boolean update(User user);
    boolean delete(int userId);
    boolean login(String email, String password);
}
