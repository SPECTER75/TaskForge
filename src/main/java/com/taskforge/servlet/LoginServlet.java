package com.taskforge.servlet;

import com.taskforge.dao.UserDAOImpl;
import com.taskforge.exception.AuthException;
import com.taskforge.model.User;
import com.taskforge.service.AuthService;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {
    private final AuthService auth = new AuthService(new UserDAOImpl());

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            User user = auth.login(req.getParameter("email"), req.getParameter("password"));

            // Session fixation prevention
            HttpSession oldSession = req.getSession(false);
            if (oldSession != null) {
                oldSession.invalidate();
            }

            req.getSession(true).setAttribute("user", user);
            resp.sendRedirect(req.getContextPath() + user.getRole().getHomePath());
        } catch (AuthException e) {
            getServletContext().log("Login failed: " + e.getMessage());
            resp.sendRedirect(req.getContextPath() + "/login.html?error=1");
        }
    }
}