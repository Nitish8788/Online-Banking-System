<%@ page contentType="text/html;charset=UTF-8" %>
<%@ page import="com.bank.util.PasswordUtil" %>
<%
  String error = (String) request.getAttribute("error");
  Object emi = request.getAttribute("emi");
%>
<!DOCTYPE html>
<html lang="en"><head>
<meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1">
<title>EMI Calculator | Gramin Bank</title>
<link rel="stylesheet" href="css/style.css"><link rel="stylesheet" href="css/extra.css">
</head><body>
<%@ include file="/WEB-INF/jspf/nav.jspf" %>
<main class="wrap">
  <section class="card"><h3>Loan EMI Calculator</h3>
    <% if (error != null) { %><div class="alert err"><%= PasswordUtil.esc(error) %></div><% } %>
    <form method="post" action="emi" class="row-form"><%@ include file="/WEB-INF/jspf/csrf.jspf" %>
      <div><label>Loan amount (&#8377;)</label><input type="number" name="amount" step="0.01" min="1" value="<%= PasswordUtil.esc(request.getParameter("amount")) %>" required></div>
      <div><label>Interest rate (% per year)</label><input type="number" name="rate" step="0.01" min="0" max="50" value="<%= PasswordUtil.esc(request.getParameter("rate")) %>" required></div>
      <div><label>Months</label><input type="number" name="months" min="1" max="360" value="<%= PasswordUtil.esc(request.getParameter("months")) %>" required></div>
      <div><button class="btn small">Calculate</button></div>
    </form>
    <p class="muted">Happy with the numbers? <a href="loans">Apply for a loan</a>.</p>
  </section>
  <% if (emi != null) { %>
  <section class="grid">
    <div class="card"><p class="muted">Monthly EMI</p><h2>&#8377; <%= emi %></h2></div>
    <div class="card"><p class="muted">Total interest</p><h2>&#8377; <%= request.getAttribute("interest") %></h2></div>
    <div class="card"><p class="muted">Total payable</p><h2>&#8377; <%= request.getAttribute("total") %></h2></div>
  </section>
  <% } %>
</main></body></html>
