package com.taskforge.servlet;

import com.taskforge.util.DatabaseConnection;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;

@WebServlet("/admin/settings")
public class AdminSettingsServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String appName = req.getParameter("appName");
        String maintenance = req.getParameter("maintenance");
        String sessionTimeout = req.getParameter("sessionTimeout");

        String sql = "REPLACE INTO system_settings (setting_key, setting_value) VALUES ('app_name', ?), ('maintenance_mode', ?), ('session_timeout', ?)";

        String message = "";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, appName);
            ps.setString(2, maintenance);
            ps.setString(3, sessionTimeout);
            ps.executeUpdate();
            message = "System configurations updated successfully!";
        } catch (Exception e) {
            message = "Settings Error: " + e.getMessage();
        }

        resp.sendRedirect(req.getContextPath() + "/admin/dashboard.html?msg=" + URLEncoder.encode(message, StandardCharsets.UTF_8));
    }
}