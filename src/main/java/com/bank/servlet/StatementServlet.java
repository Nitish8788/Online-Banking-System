package com.bank.servlet;

import com.bank.dao.AccountDAO;
import com.bank.model.Account;
import com.bank.model.User;
import com.bank.util.CsvUtil;
import com.bank.util.PdfUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;

/** Downloads the account statement (last 1000 transactions) as CSV, or PDF with ?format=pdf. */
@WebServlet("/statement")
public class StatementServlet extends HttpServlet {
    private final AccountDAO dao = new AccountDAO();

    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User u = Auth.user(req);
        if (u == null) { resp.sendRedirect("login.jsp"); return; }
        try {
            Account acc = dao.findByUser(u.id());
            if (acc == null) { resp.sendRedirect("login.jsp"); return; }
            var list = dao.history(acc.id(), 1000);
            if ("pdf".equals(req.getParameter("format"))) {
                resp.setContentType("application/pdf");
                resp.setHeader("Content-Disposition", "attachment; filename=\"statement-" + acc.accountNo() + ".pdf\"");
                PdfUtil.statement(resp.getOutputStream(), u.fullName(), acc.accountNo(), acc.balance(), list);
            } else {
                resp.setContentType("text/csv; charset=UTF-8");
                resp.setHeader("Content-Disposition", "attachment; filename=\"statement-" + acc.accountNo() + ".csv\"");
                resp.getOutputStream().write(CsvUtil.statement(list).getBytes(StandardCharsets.UTF_8));
            }
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }
}
