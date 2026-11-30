package com.bank.servlet;

import com.bank.dao.AccountDAO;
import com.bank.model.*;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {
    private final AccountDAO dao = new AccountDAO();

    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User u = (User) req.getSession().getAttribute("user");
        if (u == null) { resp.sendRedirect("login.jsp"); return; }
        try {
            Account acc = dao.findByUser(u.id());
            req.setAttribute("account", acc);
            req.setAttribute("history", dao.history(acc.id()));
            req.getRequestDispatcher("dashboard.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }
}
