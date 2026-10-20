package com.taskforge.dao;

import com.taskforge.model.Project;
import java.sql.SQLException;
import java.util.List;

public interface ProjectDAO {
    List<Project> findAll() throws SQLException;
    void insert(String title, String description, String timeline, int createdBy) throws SQLException;
    void update(int id, String title, String description, String timeline) throws SQLException;
    void delete(int id) throws SQLException;
    int countAll() throws SQLException;
}