package com.bank.servlet;

import com.bank.dao.AccountDAO;
import com.bank.dao.AuditDAO;
import com.bank.dao.FdDAO;
import com.bank.model.*;
import com.bank.util.Validator;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;

/** Fixed deposits: list, open a new FD, close an FD. */
@WebServlet("/fd")
public class FdServlet extends HttpServlet {
    private final AccountDAO accounts = new AccountDAO();
    private final FdDAO fds = new FdDAO();
    private final AuditDAO audit = new AuditDAO();

    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User u = Auth.user(req);
        if (u == null) { resp.sendRedirect("login.jsp"); return; }
        if (u.isAdmin()) { resp.sendRedirect("admin"); return; }
        try {
            Account acc = accounts.findByUser(u.id());
            if (acc == null) { resp.sendRedirect("login.jsp"); return; }
            req.setAttribute("account", acc);
            req.setAttribute("fds", fds.list(acc.id()));
            req.getRequestDispatcher("fd.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    @Override protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession();
        User u = Auth.user(req);
        if (u == null) { resp.sendRedirect("login.jsp"); return; }
        try {
            Account acc = accounts.findByUser(u.id());
            if (acc == null) throw new BankException("No bank account found.");
            if (acc.frozen()) throw new BankException("Your account is frozen. Please contact the bank.");
            String action = req.getParameter("action");
            if ("create".equals(action)) {
                java.math.BigDecimal amount = Validator.parseAmount(req.getParameter("amount"));
                int months = Validator.parseInt(req.getParameter("months"), "term");
                fds.create(acc.id(), amount, months);
                audit.log(u.email(), "FD_CREATED", amount + " for " + months + " months");
                session.setAttribute("flash", "Fixed deposit created.");
            } else if ("close".equals(action)) {
                int fdId = Validator.parseInt(req.getParameter("id"), "FD id");
                fds.close(acc.id(), fdId);
                audit.log(u.email(), "FD_CLOSED", "FD #" + fdId);
                session.setAttribute("flash", "Fixed deposit closed. Money added to your account.");
            } else {
                throw new BankException("Unknown action.");
            }
        } catch (BankException e) {
            session.setAttribute("flashError", e.getMessage());
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        resp.sendRedirect("fd");
    }
}
