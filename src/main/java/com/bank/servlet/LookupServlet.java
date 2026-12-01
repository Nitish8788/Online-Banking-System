package com.bank.servlet;

import com.bank.dao.AccountDAO;
import com.bank.model.Account;
import com.bank.model.User;
import com.bank.util.NameUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;

/** Used by the transfer form: shows a masked receiver name so you can check the account number. */
@WebServlet("/lookup")
public class LookupServlet extends HttpServlet {
    private final AccountDAO dao = new AccountDAO();

    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User u = Auth.user(req);
        if (u == null) { resp.sendError(401, "Login required"); return; }
        String acc = req.getParameter("acc");
        String answer = "NOTFOUND";
        try {
            if (acc != null && acc.trim().matches("\\d{6,12}")) {
                String holder = dao.holderName(acc.trim());
                Account mine = dao.findByUser(u.id());
                if (holder != null && mine != null && mine.accountNo().equals(acc.trim())) answer = "SELF";
                else if (holder != null) answer = "OK|" + NameUtil.mask(holder);
            }
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        resp.setContentType("text/plain; charset=UTF-8");
        resp.getOutputStream().write(answer.getBytes(StandardCharsets.UTF_8));
    }
}
