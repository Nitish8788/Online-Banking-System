package com.bank.servlet;

import com.bank.dao.AdminDAO;
import com.bank.dao.AuditDAO;
import com.bank.dao.LoanDAO;
import com.bank.model.AdminRow;
import com.bank.model.BankException;
import com.bank.model.User;
import com.bank.util.Validator;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

/** Admin panel: overview, freeze/unfreeze accounts, approve/reject loans, audit log. */
@WebServlet("/admin")
public class AdminServlet extends HttpServlet {
    private final AdminDAO dao = new AdminDAO();
    private final LoanDAO loans = new LoanDAO();
    private final AuditDAO audit = new AuditDAO();

    private boolean allowed(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User u = Auth.user(req);
        if (u == null || !u.isAdmin()) { resp.sendRedirect("login.jsp"); return false; }
        return true;
    }

    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!allowed(req, resp)) return;
        try {
            List<AdminRow> users = dao.users();
            int customers = 0, frozen = 0;
            for (AdminRow r : users) {
                if (r.accountNo() != null) customers++;
                if ("FROZEN".equals(r.status())) frozen++;
            }
            req.setAttribute("users", users);
            req.setAttribute("recent", dao.recent(20));
            req.setAttribute("customers", customers);
            req.setAttribute("frozen", frozen);
            req.setAttribute("totalBalance", dao.totalBalance());
            req.setAttribute("pendingLoans", loans.pending());
            req.setAttribute("audit", audit.recent(20));
            req.getRequestDispatcher("admin.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    @Override protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!allowed(req, resp)) return;
        HttpSession session = req.getSession();
        User admin = Auth.user(req);
        try {
            if ("loan".equals(req.getParameter("op"))) {
                int loanId = Validator.parseInt(req.getParameter("loanId"), "loan");
                boolean approve = "approve".equals(req.getParameter("decision"));
                String what = loans.decide(loanId, approve);
                audit.log(admin.email(), approve ? "LOAN_APPROVED" : "LOAN_REJECTED", what);
                session.setAttribute("flash", approve ? "Loan approved and money credited." : "Loan rejected.");
            } else {
                int accountId = Validator.parseInt(req.getParameter("accountId"), "account");
                boolean freeze = "1".equals(req.getParameter("freeze"));
                dao.setFrozen(accountId, freeze);
                audit.log(admin.email(), freeze ? "ACCOUNT_FROZEN" : "ACCOUNT_UNFROZEN", "account id " + accountId);
                session.setAttribute("flash", freeze ? "Account frozen." : "Account unfrozen.");
            }
        } catch (BankException e) {
            session.setAttribute("flashError", e.getMessage());
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        resp.sendRedirect("admin");
    }
}
