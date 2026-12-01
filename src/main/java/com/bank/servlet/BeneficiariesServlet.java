package com.bank.servlet;

import com.bank.dao.AccountDAO;
import com.bank.dao.BeneficiaryDAO;
import com.bank.model.*;
import com.bank.util.Validator;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;

/** Saved receivers: list, add, delete. */
@WebServlet("/beneficiaries")
public class BeneficiariesServlet extends HttpServlet {
    private final AccountDAO accounts = new AccountDAO();
    private final BeneficiaryDAO dao = new BeneficiaryDAO();

    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User u = Auth.user(req);
        if (u == null) { resp.sendRedirect("login.jsp"); return; }
        if (u.isAdmin()) { resp.sendRedirect("admin"); return; }
        try {
            Account acc = accounts.findByUser(u.id());
            if (acc == null) { resp.sendRedirect("login.jsp"); return; }
            req.setAttribute("bens", dao.list(acc.id()));
            req.getRequestDispatcher("beneficiaries.jsp").forward(req, resp);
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
            String action = req.getParameter("action");
            if ("add".equals(action)) {
                String nick = req.getParameter("nickname"), no = req.getParameter("accountNo");
                if (nick == null || nick.isBlank() || nick.trim().length() > 60) throw new BankException("Enter a nickname (up to 60 letters).");
                if (no == null || !no.trim().matches("\\d{6,12}")) throw new BankException("Enter a valid account number.");
                dao.add(acc.id(), nick.trim(), no.trim());
                session.setAttribute("flash", "Beneficiary saved.");
            } else if ("delete".equals(action)) {
                dao.delete(acc.id(), Validator.parseInt(req.getParameter("id"), "beneficiary"));
                session.setAttribute("flash", "Beneficiary removed.");
            } else {
                throw new BankException("Unknown action.");
            }
        } catch (BankException e) {
            session.setAttribute("flashError", e.getMessage());
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        resp.sendRedirect("beneficiaries");
    }
}
