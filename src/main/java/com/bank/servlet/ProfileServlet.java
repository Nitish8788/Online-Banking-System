package com.bank.servlet;

import com.bank.dao.AccountDAO;
import com.bank.dao.AuditDAO;
import com.bank.dao.UserDAO;
import com.bank.model.*;
import com.bank.util.Validator;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;

/** Profile page and change password. */
@WebServlet("/profile")
public class ProfileServlet extends HttpServlet {
    private final UserDAO users = new UserDAO();
    private final AccountDAO accounts = new AccountDAO();
    private final AuditDAO audit = new AuditDAO();

    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User u = Auth.user(req);
        if (u == null) { resp.sendRedirect("login.jsp"); return; }
        if (u.isAdmin()) { resp.sendRedirect("admin"); return; }
        try {
            req.setAttribute("account", accounts.findByUser(u.id()));
            req.getRequestDispatcher("profile.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    @Override protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession();
        User u = Auth.user(req);
        if (u == null) { resp.sendRedirect("login.jsp"); return; }
        String current = req.getParameter("current"), next = req.getParameter("next"), confirm = req.getParameter("confirm");
        try {
            if (!Validator.isValidPassword(next)) throw new BankException("New password must be at least 6 characters.");
            if (!next.equals(confirm)) throw new BankException("New password and confirm password do not match.");
            users.changePassword(u.id(), current == null ? "" : current, next);
            audit.log(u.email(), "PASSWORD_CHANGED", "");
            session.setAttribute("flash", "Password changed successfully.");
        } catch (BankException e) {
            session.setAttribute("flashError", e.getMessage());
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        resp.sendRedirect("profile");
    }
}
