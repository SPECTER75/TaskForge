package com.taskforge.service;

import com.taskforge.dao.UserDAO;
import com.taskforge.exception.AuthException;
import com.taskforge.model.User;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.SQLException;

public class AuthService {
    private final UserDAO userDao;

    public AuthService(UserDAO userDao) {
        this.userDao = userDao;
    }

    public User login(String email, String password) throws AuthException {
        if (email == null || email.isBlank() || password == null || password.isEmpty()) {
            throw new AuthException("Email and password are required");
        }
        try {
            User user = userDao.findByEmail(email.trim().toLowerCase());
            if (user == null || !BCrypt.checkpw(password, user.getPasswordHash())) {
                throw new AuthException("Invalid email or password");
            }
            return user;
        } catch (SQLException e) {
            throw new AuthException("Database error, try again later", e);
        }
    }
}