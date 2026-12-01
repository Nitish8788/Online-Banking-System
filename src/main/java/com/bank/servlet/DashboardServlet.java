package com.bank.servlet;

import com.bank.dao.AccountDAO;
import com.bank.model.*;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;

@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {
    private final AccountDAO dao = new AccountDAO();

    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User u = Auth.user(req);
        if (u == null) { resp.sendRedirect("login.jsp"); return; }
        if (u.isAdmin()) { resp.sendRedirect("admin"); return; }
        try {
            Account acc = dao.findByUser(u.id());
            if (acc == null) { resp.sendRedirect("login.jsp"); return; }
            BigDecimal[] sum = dao.summary(acc.id());
            req.setAttribute("account", acc);
            req.setAttribute("history", dao.history(acc.id(), 5));
            req.setAttribute("totalIn", sum[0]);
            req.setAttribute("totalOut", sum[1]);
            req.getRequestDispatcher("dashboard.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }
}
