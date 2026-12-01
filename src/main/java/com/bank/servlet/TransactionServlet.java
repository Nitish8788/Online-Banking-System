package com.bank.servlet;

import com.bank.dao.AccountDAO;
import com.bank.dao.AuditDAO;
import com.bank.model.*;
import com.bank.util.Validator;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;

/** Handles deposit, withdraw and transfer via the "action" form field. */
@WebServlet("/transaction")
public class TransactionServlet extends HttpServlet {
    private final AccountDAO dao = new AccountDAO();
    private final AuditDAO audit = new AuditDAO();

    @Override protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession();
        User u = Auth.user(req);
        if (u == null) { resp.sendRedirect("login.jsp"); return; }
        try {
            Account acc = dao.findByUser(u.id());
            if (acc == null) throw new BankException("No bank account found.");
            if (acc.frozen()) throw new BankException("Your account is frozen. Please contact the bank.");
            BigDecimal amt = Validator.parseAmount(req.getParameter("amount"));
            String action = req.getParameter("action");
            if (action == null) throw new BankException("Unknown action.");
            switch (action) {
                case "deposit"  -> dao.deposit(acc.id(), amt);
                case "withdraw" -> dao.withdraw(acc.id(), amt);
                case "transfer" -> {
                    String to = req.getParameter("to");
                    if (to == null || to.isBlank()) throw new BankException("Enter the receiver account number.");
                    dao.transfer(acc.id(), to.trim(), amt);
                    audit.log(u.email(), "TRANSFER", amt + " to " + to.trim());
                }
                default -> throw new BankException("Unknown action.");
            }
            session.setAttribute("flash", "Transaction successful.");
        } catch (BankException e) {
            session.setAttribute("flashError", e.getMessage());
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        resp.sendRedirect("dashboard");
    }
}
