package com.apartmentrentalsystem.main.service;

import com.apartmentrentalsystem.main.model.User;
import com.apartmentrentalsystem.main.repository.UserRepository;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.List;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class UserServiceImpl implements UserService {
    private static final String PASSWORD_HASH_PREFIX = "pbkdf2-sha256";
    private static final int PASSWORD_HASH_ITERATIONS = 310_000;
    private static final SecureRandom PASSWORD_RANDOM = new SecureRandom();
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
        user.setPasswordHash(hashPassword(user.getPasswordHash()));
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
        if (!isPasswordHash(user.getPasswordHash())) {
            user.setPasswordHash(hashPassword(user.getPasswordHash()));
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
        String storedPassword = user.getPasswordHash();
        if (isPasswordHash(storedPassword)) {
            if (!verifyPassword(password, storedPassword)) return null;
        } else {
            // Keep existing plaintext accounts working and upgrade them on successful sign-in.
            if (!password.equals(storedPassword)) return null;
            user.setPasswordHash(hashPassword(password));
            if (!userRepository.update(user)) return null;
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

    private String hashPassword(String password) {
        byte[] salt = new byte[16];
        PASSWORD_RANDOM.nextBytes(salt);
        byte[] hash = derivePasswordHash(password, salt, PASSWORD_HASH_ITERATIONS);
        return PASSWORD_HASH_PREFIX + "$" + PASSWORD_HASH_ITERATIONS + "$"
                + Base64.getEncoder().encodeToString(salt) + "$"
                + Base64.getEncoder().encodeToString(hash);
    }

    private boolean isPasswordHash(String value) {
        return value != null && value.startsWith(PASSWORD_HASH_PREFIX + "$");
    }

    private boolean verifyPassword(String password, String encoded) {
        try {
            String[] parts = encoded.split("\\$", -1);
            if (parts.length != 4) return false;
            int iterations = Integer.parseInt(parts[1]);
            if (iterations < 1) return false;
            byte[] salt = Base64.getDecoder().decode(parts[2]);
            byte[] expected = Base64.getDecoder().decode(parts[3]);
            return MessageDigest.isEqual(expected, derivePasswordHash(password, salt, iterations));
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private byte[] derivePasswordHash(String password, byte[] salt, int iterations) {
        PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, iterations, 256);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("PBKDF2 password hashing is unavailable", e);
        } finally {
            spec.clearPassword();
        }
    }
}
