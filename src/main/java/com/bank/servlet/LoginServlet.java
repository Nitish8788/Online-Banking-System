package com.bank.servlet;

import com.bank.dao.AuditDAO;
import com.bank.dao.UserDAO;
import com.bank.model.User;
import com.bank.util.LoginGuard;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {
    /** 5 wrong passwords lock that email for 5 minutes. */
    private static final LoginGuard GUARD = new LoginGuard(5, 5 * 60 * 1000L);
    private final UserDAO dao = new UserDAO();
    private final AuditDAO audit = new AuditDAO();

    @Override protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String email = req.getParameter("email"), pass = req.getParameter("password");
        String key = email == null ? "" : email.trim().toLowerCase();
        long now = System.currentTimeMillis();
        try {
            if (GUARD.isLocked(key, now)) {
                long minutes = (GUARD.remainingMillis(key, now) + 59_999) / 60_000;
                fail(req, resp, "Too many wrong attempts. Try again in " + minutes + " minute(s).");
                return;
            }
            User u = (email == null || pass == null) ? null : dao.login(key, pass);
            if (u == null) {
                GUARD.recordFailure(key, now);
                audit.log(key, "LOGIN_FAILED", "");
                fail(req, resp, "Invalid email or password.");
                return;
            }
            GUARD.recordSuccess(key);
            audit.log(u.email(), "LOGIN", "");
            req.getSession().invalidate();            // prevent session fixation
            HttpSession session = req.getSession(true);
            session.setMaxInactiveInterval(15 * 60);  // auto logout after 15 minutes idle
            session.setAttribute("user", u);
            resp.sendRedirect(u.isAdmin() ? "admin" : "dashboard");
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    private void fail(HttpServletRequest req, HttpServletResponse resp, String msg) throws ServletException, IOException {
        req.setAttribute("error", msg);
        req.getRequestDispatcher("login.jsp").forward(req, resp);
    }
}
