package com.taskforge.dao;

import com.taskforge.model.Task;
import java.sql.SQLException;
import java.util.List;

public interface TaskDAO {
    List<Task> findAll() throws SQLException;
    List<Task> findByAssignee(int assigneeId) throws SQLException;
    void insert(String title, String type, String status, int projectId, int assigneeId) throws SQLException;
    void updateStatus(int taskId, String status) throws SQLException;
}