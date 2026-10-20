package com.taskforge.listener;

import com.taskforge.dao.UserDAO;
import com.taskforge.dao.UserDAOImpl;
import com.taskforge.util.DatabaseConnection;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import org.mindrot.jbcrypt.BCrypt;

@WebListener
public class AppStartupListener implements ServletContextListener {
    @Override
    public void contextInitialized(ServletContextEvent sce) {
        try {
            UserDAO dao = new UserDAOImpl();
            if (dao.countAll() == 0) {
                String hashedPass = BCrypt.hashpw("Admin@123", BCrypt.gensalt());
                dao.insert("System Admin", "admin@taskforge.com", hashedPass, "ADMIN");
                sce.getServletContext().log("Seeded default admin account: admin@taskforge.com / Admin@123");
            }
        } catch (Exception e) {
            sce.getServletContext().log("Startup database seeding failed", e);
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        DatabaseConnection.shutdown();
    }
}