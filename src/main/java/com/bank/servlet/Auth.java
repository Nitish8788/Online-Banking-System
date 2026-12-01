package com.bank.servlet;

import com.bank.model.User;
import jakarta.servlet.http.HttpServletRequest;

/** Small helpers to read the logged-in user from the session. */
final class Auth {
    private Auth() { }

    static User user(HttpServletRequest req) {
        return (User) req.getSession().getAttribute("user");
    }
}
