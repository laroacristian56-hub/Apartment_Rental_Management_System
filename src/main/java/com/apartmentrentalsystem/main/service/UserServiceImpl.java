package com.apartmentrentalsystem.main.service;

import com.apartmentrentalsystem.main.model.User;
import com.apartmentrentalsystem.main.repository.UserRepository;
import java.util.List;

public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;

    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public boolean addUser(User user) {
        if (!isValidUser(user, true)) {
            return false;
        }
        if (user.getRole() == null || user.getRole().isBlank()) {
            user.setRole("TENANT");
        }
        if (userRepository.findByEmail(user.getEmail().trim()) != null) {
            return false;
        }
        return userRepository.create(user);
    }

    @Override
    public User getUserById(int userId) {
        return userRepository.findById(userId);
    }

    @Override
    public User getUserByEmail(String email) {
        if (email == null || email.isBlank()) {
            return null;
        }
        return userRepository.findByEmail(email.trim());
    }

    @Override
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @Override
    public boolean updateUser(User user) {
        if (!isValidUser(user, false)) {
            return false;
        }
        if (userRepository.findById(user.getUserId()) == null) {
            return false;
        }
        return userRepository.update(user);
    }

    @Override
    public boolean deleteUser(int userId) {
        if (userRepository.findById(userId) == null) {
            return false;
        }
        return userRepository.delete(userId);
    }

    @Override
    public boolean login(String email, String password) {
        return authenticate(email, password) != null;
    }

    @Override
    public User authenticate(String email, String password) {
        if (email == null || email.isBlank() || password == null || password.isBlank()) {
            return null;
        }
        User user = userRepository.findByEmail(email.trim());
        if (user == null || !user.isActive()) {
            return null;
        }
        if (!password.equals(user.getPasswordHash())) {
            return null;
        }
        return user;
    }

    private boolean isValidUser(User user, boolean requirePassword) {
        if (user == null) {
            return false;
        }
        if (user.getFullName() == null || user.getFullName().isBlank()) {
            return false;
        }
        if (user.getEmail() == null || !user.getEmail().contains("@")) {
            return false;
        }
        if (requirePassword && (user.getPasswordHash() == null || user.getPasswordHash().isBlank())) {
            return false;
        }
        return true;
    }
}
