package com.bank.servlet;

import com.bank.dao.UserDAO;
import com.bank.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {
    private final UserDAO dao = new UserDAO();

    @Override protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String email = req.getParameter("email"), pass = req.getParameter("password");
        try {
            User u = (email == null || pass == null) ? null : dao.login(email.trim().toLowerCase(), pass);
            if (u == null) {
                req.setAttribute("error", "Invalid email or password.");
                req.getRequestDispatcher("login.jsp").forward(req, resp);
                return;
            }
            req.getSession().invalidate();            // prevent session fixation
            HttpSession session = req.getSession(true);
            session.setMaxInactiveInterval(15 * 60);  // auto logout after 15 minutes idle
            session.setAttribute("user", u);
            resp.sendRedirect(u.isAdmin() ? "admin" : "dashboard");
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }
}
