package com.bank.servlet;

import com.bank.dao.UserDAO;
import com.bank.model.BankException;
import com.bank.util.PasswordUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {
    private final UserDAO dao = new UserDAO();

    @Override protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String name = req.getParameter("name"), email = req.getParameter("email"), pass = req.getParameter("password");
        if (name == null || name.isBlank() || email == null || email.isBlank() || pass == null || pass.length() < 6) {
            fail(req, resp, "Fill all fields (password min 6 chars)."); return;
        }
        try {
            dao.register(name.trim(), email.trim().toLowerCase(), PasswordUtil.hash(pass));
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
