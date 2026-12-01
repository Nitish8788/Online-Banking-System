<%@ page contentType="text/html;charset=UTF-8" %>
<%@ page import="com.bank.util.PasswordUtil" %>
<!DOCTYPE html>
<html lang="en"><head>
<meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1">
<title>Login | Gramin Bank</title><link rel="stylesheet" href="css/style.css">
</head><body class="auth">
<form class="card auth-card" method="post" action="login">
  <%@ include file="/WEB-INF/jspf/csrf.jspf" %>
  <h1>Gramin Bank</h1><p class="muted">Sign in to your account</p>
  <% if (request.getAttribute("error") != null) { %><div class="alert err"><%= PasswordUtil.esc((String) request.getAttribute("error")) %></div><% } %>
  <% if (request.getParameter("registered") != null) { %><div class="alert ok">Account created. Please log in.</div><% } %>
  <label>Email</label><input type="email" name="email" required>
  <label>Password</label><input type="password" name="password" required>
  <button class="btn">Login</button>
  <p class="muted">New here? <a href="register.jsp">Create account</a></p>
</form></body></html>
