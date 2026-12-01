<%@ page contentType="text/html;charset=UTF-8" %>
<%@ page import="com.bank.util.PasswordUtil" %>
<!DOCTYPE html>
<html lang="en"><head>
<meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1">
<title>Register | Gramin Bank</title><link rel="stylesheet" href="css/style.css">
</head><body class="auth">
<form class="card auth-card" method="post" action="register">
  <%@ include file="/WEB-INF/jspf/csrf.jspf" %>
  <h1>Open an Account</h1><p class="muted">Takes less than a minute</p>
  <% if (request.getAttribute("error") != null) { %><div class="alert err"><%= PasswordUtil.esc((String) request.getAttribute("error")) %></div><% } %>
  <label>Full name</label><input name="name" required>
  <label>Email</label><input type="email" name="email" required>
  <label>Password (min 6)</label><input type="password" name="password" minlength="6" required>
  <button class="btn">Register</button>
  <p class="muted">Already registered? <a href="login.jsp">Login</a></p>
</form></body></html>
