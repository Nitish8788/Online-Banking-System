package com.bank.servlet;

import com.bank.dao.AccountDAO;
import com.bank.model.*;
import com.bank.util.Validator;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Set;

/** Full transaction history with type/date filters and pagination (10 per page). */
@WebServlet("/transactions")
public class TransactionsServlet extends HttpServlet {
    private static final int PAGE_SIZE = 10;
    private static final Set<String> TYPES = Set.of("DEPOSIT", "WITHDRAW", "TRANSFER_IN", "TRANSFER_OUT");
    private final AccountDAO dao = new AccountDAO();

    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User u = Auth.user(req);
        if (u == null) { resp.sendRedirect("login.jsp"); return; }
        if (u.isAdmin()) { resp.sendRedirect("admin"); return; }
        try {
            Account acc = dao.findByUser(u.id());
            if (acc == null) { resp.sendRedirect("login.jsp"); return; }

            String type = req.getParameter("type");
            if (type == null || !TYPES.contains(type)) type = "";
            String from = Validator.isValidDate(req.getParameter("from")) ? req.getParameter("from").trim() : "";
            String to = Validator.isValidDate(req.getParameter("to")) ? req.getParameter("to").trim() : "";

            int total = dao.count(acc.id(), type, from, to);
            int pages = Math.max(1, (total + PAGE_SIZE - 1) / PAGE_SIZE);
            int page = 1;
            try {
                page = Integer.parseInt(req.getParameter("page"));
            } catch (NumberFormatException ignored) {
                // keep page 1
            }
            page = Math.min(Math.max(page, 1), pages);

            req.setAttribute("items", dao.search(acc.id(), type, from, to, PAGE_SIZE, (page - 1) * PAGE_SIZE));
            req.setAttribute("total", total);
            req.setAttribute("page", page);
            req.setAttribute("pages", pages);
            req.setAttribute("fType", type);
            req.setAttribute("fFrom", from);
            req.setAttribute("fTo", to);
            req.setAttribute("qs", "&type=" + type + "&from=" + from + "&to=" + to);
            req.getRequestDispatcher("transactions.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }
}
