package com.bank.servlet;

import com.bank.dao.AdminDAO;
import com.bank.model.AdminRow;
import com.bank.model.BankException;
import com.bank.model.User;
import com.bank.util.Validator;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

/** Admin panel: overview of all users/accounts/transactions, freeze or unfreeze accounts. */
@WebServlet("/admin")
public class AdminServlet extends HttpServlet {
    private final AdminDAO dao = new AdminDAO();

    private boolean allowed(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User u = Auth.user(req);
        if (u == null || !u.isAdmin()) { resp.sendRedirect("login.jsp"); return false; }
        return true;
    }

    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!allowed(req, resp)) return;
        try {
            List<AdminRow> users = dao.users();
            int customers = 0, frozen = 0;
            for (AdminRow r : users) {
                if (r.accountNo() != null) customers++;
                if ("FROZEN".equals(r.status())) frozen++;
            }
            req.setAttribute("users", users);
            req.setAttribute("recent", dao.recent(20));
            req.setAttribute("customers", customers);
            req.setAttribute("frozen", frozen);
            req.setAttribute("totalBalance", dao.totalBalance());
            req.getRequestDispatcher("admin.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    @Override protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!allowed(req, resp)) return;
        HttpSession session = req.getSession();
        try {
            int accountId = Validator.parseInt(req.getParameter("accountId"), "account");
            boolean freeze = "1".equals(req.getParameter("freeze"));
            dao.setFrozen(accountId, freeze);
            session.setAttribute("flash", freeze ? "Account frozen." : "Account unfrozen.");
        } catch (BankException e) {
            session.setAttribute("flashError", e.getMessage());
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        resp.sendRedirect("admin");
    }
}
