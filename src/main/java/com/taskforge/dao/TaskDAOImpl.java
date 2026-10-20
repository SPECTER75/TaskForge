package com.taskforge.dao;

import com.taskforge.model.Task;
import com.taskforge.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TaskDAOImpl implements TaskDAO {

    @Override
    public List<Task> findAll() throws SQLException {
        List<Task> tasks = new ArrayList<>();
        String sql = "SELECT t.id, t.title, t.type, t.status, t.project_id, COALESCE(p.title, 'General') AS project_title, " +
                "t.assignee_id, COALESCE(u.name, 'Unassigned') AS assignee_name " +
                "FROM tasks t " +
                "LEFT JOIN projects p ON t.project_id = p.id " +
                "LEFT JOIN users u ON t.assignee_id = u.id " +
                "ORDER BY t.id DESC";
        try (Connection c = DatabaseConnection.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                tasks.add(new Task(
                        rs.getInt("id"),
                        rs.getString("title"),
                        rs.getString("type"),
                        rs.getString("status"),
                        rs.getInt("project_id"),
                        rs.getString("project_title"),
                        rs.getInt("assignee_id"),
                        rs.getString("assignee_name")
                ));
            }
        }
        return tasks;
    }

    @Override
    public List<Task> findByAssignee(int assigneeId) throws SQLException {
        List<Task> tasks = new ArrayList<>();
        String sql = "SELECT t.id, t.title, t.type, t.status, t.project_id, COALESCE(p.title, 'General') AS project_title, " +
                "t.assignee_id, COALESCE(u.name, 'Unassigned') AS assignee_name " +
                "FROM tasks t " +
                "LEFT JOIN projects p ON t.project_id = p.id " +
                "LEFT JOIN users u ON t.assignee_id = u.id " +
                "WHERE t.assignee_id = ? " +
                "ORDER BY t.id DESC";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, assigneeId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    tasks.add(new Task(
                            rs.getInt("id"),
                            rs.getString("title"),
                            rs.getString("type"),
                            rs.getString("status"),
                            rs.getInt("project_id"),
                            rs.getString("project_title"),
                            rs.getInt("assignee_id"),
                            rs.getString("assignee_name")
                    ));
                }
            }
        }
        return tasks;
    }

    @Override
    public void insert(String title, String type, String status, int projectId, int assigneeId) throws SQLException {
        String sql = "INSERT INTO tasks (title, type, status, project_id, assignee_id) VALUES (?, ?, ?, ?, ?)";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, title);
            ps.setString(2, type);
            ps.setString(3, status);
            ps.setInt(4, projectId);
            ps.setInt(5, assigneeId);
            ps.executeUpdate();
        }
    }

    @Override
    public void updateStatus(int taskId, String status) throws SQLException {
        String sql = "UPDATE tasks SET status = ? WHERE id = ?";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, taskId);
            ps.executeUpdate();
        }
    }
}