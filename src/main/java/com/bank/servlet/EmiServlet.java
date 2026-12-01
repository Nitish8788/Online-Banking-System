package com.bank.servlet;

import com.bank.model.BankException;
import com.bank.model.User;
import com.bank.util.FinanceUtil;
import com.bank.util.Validator;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.math.BigDecimal;

/** Loan EMI calculator. */
@WebServlet("/emi")
public class EmiServlet extends HttpServlet {

    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (Auth.user(req) == null) { resp.sendRedirect("login.jsp"); return; }
        req.getRequestDispatcher("emi.jsp").forward(req, resp);
    }

    @Override protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User u = Auth.user(req);
        if (u == null) { resp.sendRedirect("login.jsp"); return; }
        try {
            BigDecimal principal = Validator.parseAmount(req.getParameter("amount"));
            BigDecimal rate;
            try {
                rate = new BigDecimal(req.getParameter("rate").trim());
            } catch (NumberFormatException | NullPointerException e) {
                throw new BankException("Enter a valid interest rate.");
            }
            if (rate.signum() < 0 || rate.compareTo(new BigDecimal("50")) > 0)
                throw new BankException("Interest rate must be between 0 and 50.");
            int months = Validator.parseInt(req.getParameter("months"), "number of months");
            if (months < 1 || months > 360) throw new BankException("Months must be between 1 and 360.");

            BigDecimal emi = FinanceUtil.emi(principal, rate, months);
            BigDecimal total = FinanceUtil.totalPayable(emi, months);
            req.setAttribute("emi", emi);
            req.setAttribute("total", total);
            req.setAttribute("interest", total.subtract(principal));
        } catch (BankException e) {
            req.setAttribute("error", e.getMessage());
        }
        req.getRequestDispatcher("emi.jsp").forward(req, resp);
    }
}
