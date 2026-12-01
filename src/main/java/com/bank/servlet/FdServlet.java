package com.bank.servlet;

import com.bank.dao.AccountDAO;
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
                fds.create(acc.id(), Validator.parseAmount(req.getParameter("amount")),
                        Validator.parseInt(req.getParameter("months"), "term"));
                session.setAttribute("flash", "Fixed deposit created.");
            } else if ("close".equals(action)) {
                fds.close(acc.id(), Validator.parseInt(req.getParameter("id"), "FD id"));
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
