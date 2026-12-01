package com.bank.servlet;

import com.bank.dao.AccountDAO;
import com.bank.dao.AuditDAO;
import com.bank.dao.LoanDAO;
import com.bank.model.*;
import com.bank.util.FinanceUtil;
import com.bank.util.Validator;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;

/** Customers apply for a loan here; the admin decides in the admin panel. */
@WebServlet("/loans")
public class LoansServlet extends HttpServlet {
    private final AccountDAO accounts = new AccountDAO();
    private final LoanDAO loans = new LoanDAO();
    private final AuditDAO audit = new AuditDAO();

    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User u = Auth.user(req);
        if (u == null) { resp.sendRedirect("login.jsp"); return; }
        if (u.isAdmin()) { resp.sendRedirect("admin"); return; }
        try {
            Account acc = accounts.findByUser(u.id());
            if (acc == null) { resp.sendRedirect("login.jsp"); return; }
            req.setAttribute("loans", loans.list(acc.id()));
            req.getRequestDispatcher("loans.jsp").forward(req, resp);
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
            BigDecimal amount = Validator.parseAmount(req.getParameter("amount"));
            int months = Validator.parseInt(req.getParameter("months"), "number of months");
            if (amount.compareTo(FinanceUtil.MAX_LOAN) > 0) throw new BankException("Maximum loan amount is Rs. 5,00,000.");
            if (months < 3 || months > 60) throw new BankException("Loan term must be between 3 and 60 months.");
            loans.apply(acc.id(), amount, months);
            audit.log(u.email(), "LOAN_APPLIED", amount + " for " + months + " months");
            session.setAttribute("flash", "Loan application submitted. The bank will review it.");
        } catch (BankException e) {
            session.setAttribute("flashError", e.getMessage());
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        resp.sendRedirect("loans");
    }
}
