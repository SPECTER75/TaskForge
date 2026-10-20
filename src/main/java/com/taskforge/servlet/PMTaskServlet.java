package com.taskforge.servlet;

import com.google.gson.Gson;
import com.taskforge.dao.TaskDAO;
import com.taskforge.dao.TaskDAOImpl;
import com.taskforge.model.Task;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

@WebServlet("/pm/tasks")
public class PMTaskServlet extends HttpServlet {
    private final TaskDAO taskDao = new TaskDAOImpl();
    private final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        try {
            List<Task> tasks = taskDao.findAll();
            resp.getWriter().write(gson.toJson(tasks));
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().write("{\"error\":\"Failed to fetch tasks\"}");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String title = req.getParameter("title");
        String type = req.getParameter("type");
        String status = req.getParameter("status");
        //  (Safe Parsing):
        String projParam = req.getParameter("projectId");
        String assigneeParam = req.getParameter("assigneeId");

        int projectId = (projParam != null && !projParam.trim().isEmpty()) ? Integer.parseInt(projParam.trim()) : 0;
        int assigneeId = (assigneeParam != null && !assigneeParam.trim().isEmpty()) ? Integer.parseInt(assigneeParam.trim()) : 0;

        String message;
        try {
            taskDao.insert(title, type, status, projectId, assigneeId);
            message = "Task '" + title + "' assigned successfully!";
        } catch (Exception e) {
            message = "Error assigning task: " + e.getMessage();
        }

        resp.sendRedirect(req.getContextPath() + "/pm/dashboard.html?msg=" + URLEncoder.encode(message, StandardCharsets.UTF_8));
    }
}