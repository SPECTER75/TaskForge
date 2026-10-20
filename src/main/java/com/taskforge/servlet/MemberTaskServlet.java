package com.taskforge.servlet;

import com.google.gson.Gson;
import com.taskforge.dao.TaskDAO;
import com.taskforge.dao.TaskDAOImpl;
import com.taskforge.model.Task;
import com.taskforge.model.User;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.util.List;

@WebServlet("/member/tasks")
public class MemberTaskServlet extends HttpServlet {
    private final TaskDAO taskDao = new TaskDAOImpl();
    private final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        HttpSession session = req.getSession(false);
        User currentUser = (session != null) ? (User) session.getAttribute("user") : null;

        if (currentUser == null) {
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        try {
            List<Task> myTasks = taskDao.findByAssignee(currentUser.getId());
            resp.getWriter().write(gson.toJson(myTasks));
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().write("{\"error\":\"Failed to fetch member tasks\"}");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        int taskId = Integer.parseInt(req.getParameter("taskId"));
        String status = req.getParameter("status");

        try {
            taskDao.updateStatus(taskId, status);
            resp.setStatus(HttpServletResponse.SC_OK);
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }
}