package com.taskforge.servlet;

import com.google.gson.Gson;
import com.taskforge.dao.ProjectDAO;
import com.taskforge.dao.ProjectDAOImpl;
import com.taskforge.model.Project;
import com.taskforge.model.User;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

@WebServlet("/admin/projects")
public class AdminProjectServlet extends HttpServlet {
    private final ProjectDAO projectDao = new ProjectDAOImpl();
    private final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        try {
            List<Project> projects = projectDao.findAll();
            resp.getWriter().write(gson.toJson(projects));
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().write("{\"error\":\"Failed to fetch projects\"}");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String action = req.getParameter("action");
        String message = "";
        HttpSession session = req.getSession(false);
        User currentUser = (session != null) ? (User) session.getAttribute("user") : null;
        int adminId = (currentUser != null) ? currentUser.getId() : 1;

        try {
            if ("create".equalsIgnoreCase(action)) {
                String title = req.getParameter("title");
                String description = req.getParameter("description");
                String timeline = req.getParameter("timeline");

                projectDao.insert(title, description, timeline, adminId);
                message = "Project '" + title + "' created successfully!";
            } else if ("update".equalsIgnoreCase(action)) {
                int id = Integer.parseInt(req.getParameter("id"));
                String title = req.getParameter("title");
                String description = req.getParameter("description");
                String timeline = req.getParameter("timeline");

                projectDao.update(id, title, description, timeline);
                message = "Project ID #" + id + " updated successfully!";
            } else if ("delete".equalsIgnoreCase(action)) {
                int id = Integer.parseInt(req.getParameter("id"));
                projectDao.delete(id);
                message = "Project ID #" + id + " deleted successfully!";
            }
        } catch (Exception e) {
            message = "Error: " + e.getMessage();
        }

        resp.sendRedirect(req.getContextPath() + "/admin/dashboard.html?msg=" + URLEncoder.encode(message, StandardCharsets.UTF_8));
    }
}