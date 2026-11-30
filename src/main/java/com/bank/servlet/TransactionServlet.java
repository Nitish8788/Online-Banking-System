package com.bank.servlet;

import com.bank.dao.AccountDAO;
import com.bank.model.*;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;

/** Handles deposit, withdraw and transfer via the "action" form field. */
@WebServlet("/transaction")
public class TransactionServlet extends HttpServlet {
    private final AccountDAO dao = new AccountDAO();

    @Override protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession();
        User u = (User) session.getAttribute("user");
        if (u == null) { resp.sendRedirect("login.jsp"); return; }
        try {
            Account acc = dao.findByUser(u.id());
            BigDecimal amt = new BigDecimal(req.getParameter("amount")).setScale(2, RoundingMode.HALF_UP);
            if (amt.signum() <= 0) throw new BankException("Amount must be greater than zero.");
            switch (req.getParameter("action")) {
                case "deposit"  -> dao.deposit(acc.id(), amt);
                case "withdraw" -> dao.withdraw(acc.id(), amt);
                case "transfer" -> dao.transfer(acc.id(), req.getParameter("to").trim(), amt);
                default -> throw new BankException("Unknown action.");
            }
            session.setAttribute("flash", "Transaction successful.");
        } catch (BankException e) {
            session.setAttribute("flashError", e.getMessage());
        } catch (NumberFormatException | NullPointerException e) {
            session.setAttribute("flashError", "Enter a valid amount.");
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        resp.sendRedirect("dashboard");
    }
}
