package com.taskforge.dao;

import com.taskforge.model.User;
import java.sql.SQLException;
import java.util.List;

public interface UserDAO {
    User findByEmail(String email) throws SQLException;
    int countAll() throws SQLException;
    void insert(String name, String email, String passwordHash, String role) throws SQLException;
    List<User> findAll() throws SQLException;
    void update(int id, String name, String email, String role) throws SQLException;
    void delete(int id) throws SQLException;
}