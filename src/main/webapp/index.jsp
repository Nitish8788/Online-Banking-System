<%@ page contentType="text/html;charset=UTF-8" %>
<%
  com.bank.model.User lu = (com.bank.model.User) session.getAttribute("user");
  if (lu != null) { response.sendRedirect(lu.isAdmin() ? "admin" : "dashboard"); return; }
%>
<!DOCTYPE html>
<html lang="en"><head>
<meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1">
<title>Gramin Bank | Simple, safe banking</title>
<link rel="stylesheet" href="css/style.css"><link rel="stylesheet" href="css/extra.css">
</head><body class="landing">
<header class="nav"><strong>Gramin Bank</strong>
  <span class="who"><a href="login.jsp">Login</a> &middot; <a href="register.jsp">Open account</a></span></header>
<main class="wrap">
  <section class="hero">
    <h1>Banking that is simple, safe and close to you.</h1>
    <p>Open an account in a minute. Deposit, withdraw, transfer, save in fixed deposits and apply for loans, all in one place.</p>
    <div class="hero-actions"><a class="btn small gold" href="register.jsp">Open an account</a><a class="btn small ghost" href="login.jsp">Login</a></div>
  </section>
  <section class="grid features">
    <div class="card"><h3>Safe by design</h3><p class="muted">Passwords are hashed with BCrypt, every form is CSRF-protected, and repeated wrong logins are locked.</p></div>
    <div class="card"><h3>Save and grow</h3><p class="muted">Fixed deposits with up to 7.5% interest, compounded quarterly.</p></div>
    <div class="card"><h3>Loans made clear</h3><p class="muted">Check your EMI first, then apply. No hidden numbers.</p></div>
    <div class="card"><h3>Always on record</h3><p class="muted">Filter your history, download CSV or PDF statements any time.</p></div>
  </section>
</main></body></html>
