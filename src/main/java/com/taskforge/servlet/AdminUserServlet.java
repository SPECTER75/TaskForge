package com.taskforge.servlet;

import com.google.gson.Gson;
import com.taskforge.dao.UserDAO;
import com.taskforge.dao.UserDAOImpl;
import com.taskforge.model.User;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import org.mindrot.jbcrypt.BCrypt;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

@WebServlet("/admin/users")
public class AdminUserServlet extends HttpServlet {
    private final UserDAO userDao = new UserDAOImpl();
    private final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        try {
            List<User> users = userDao.findAll();
            resp.getWriter().write(gson.toJson(users));
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().write("{\"error\":\"Failed to fetch users\"}");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String action = req.getParameter("action");
        String message = "";

        try {
            if ("create".equalsIgnoreCase(action)) {
                String name = req.getParameter("name");
                String email = req.getParameter("email");
                String role = req.getParameter("role");
                String password = req.getParameter("password");

                String hash = BCrypt.hashpw(password, BCrypt.gensalt());
                userDao.insert(name, email, hash, role);
                message = "User '" + name + "' created successfully!";
            } else if ("update".equalsIgnoreCase(action)) {
                int id = Integer.parseInt(req.getParameter("id"));
                String name = req.getParameter("name");
                String email = req.getParameter("email");
                String role = req.getParameter("role");

                userDao.update(id, name, email, role);
                message = "User ID #" + id + " updated successfully!";
            } else if ("delete".equalsIgnoreCase(action)) {
                int id = Integer.parseInt(req.getParameter("id"));
                userDao.delete(id);
                message = "User ID #" + id + " deleted successfully!";
            }
        } catch (Exception e) {
            message = "Error: " + e.getMessage();
        }

        resp.sendRedirect(req.getContextPath() + "/admin/dashboard.html?msg=" + URLEncoder.encode(message, StandardCharsets.UTF_8));
    }
}