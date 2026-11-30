package com.bank.servlet;

import com.bank.dao.AccountDAO;
import com.bank.model.Account;
import com.bank.model.User;
import com.bank.util.CsvUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;

/** Downloads the account statement (last 1000 transactions) as a CSV file. */
@WebServlet("/statement")
public class StatementServlet extends HttpServlet {
    private final AccountDAO dao = new AccountDAO();

    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User u = (User) req.getSession().getAttribute("user");
        if (u == null) { resp.sendRedirect("login.jsp"); return; }
        try {
            Account acc = dao.findByUser(u.id());
            String csv = CsvUtil.statement(dao.history(acc.id(), 1000));
            resp.setContentType("text/csv; charset=UTF-8");
            resp.setHeader("Content-Disposition", "attachment; filename=\"statement-" + acc.accountNo() + ".csv\"");
            resp.getOutputStream().write(csv.getBytes(StandardCharsets.UTF_8));
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }
}
