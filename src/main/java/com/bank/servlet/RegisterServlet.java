package com.bank.servlet;

import com.bank.dao.AuditDAO;
import com.bank.dao.UserDAO;
import com.bank.model.BankException;
import com.bank.util.PasswordUtil;
import com.bank.util.Validator;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {
    private final UserDAO dao = new UserDAO();
    private final AuditDAO audit = new AuditDAO();

    @Override protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String name = req.getParameter("name"), email = req.getParameter("email"), pass = req.getParameter("password");
        if (!Validator.isValidName(name)) { fail(req, resp, "Please enter your name."); return; }
        if (!Validator.isValidEmail(email)) { fail(req, resp, "Please enter a valid email."); return; }
        if (!Validator.isValidPassword(pass)) { fail(req, resp, "Password must be at least 6 characters."); return; }
        try {
            dao.register(name.trim(), email.trim().toLowerCase(), PasswordUtil.hash(pass));
            audit.log(email.trim().toLowerCase(), "REGISTER", "");
            resp.sendRedirect("login.jsp?registered=1");
        } catch (BankException e) {
            fail(req, resp, e.getMessage());
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    private void fail(HttpServletRequest req, HttpServletResponse resp, String msg) throws ServletException, IOException {
        req.setAttribute("error", msg);
        req.getRequestDispatcher("register.jsp").forward(req, resp);
    }
}
