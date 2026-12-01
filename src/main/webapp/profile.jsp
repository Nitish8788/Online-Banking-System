<%@ page contentType="text/html;charset=UTF-8" %>
<%@ page import="com.bank.model.*, com.bank.util.PasswordUtil" %>
<%
  User me = (User) session.getAttribute("user");
  Account acc = (Account) request.getAttribute("account");
%>
<!DOCTYPE html>
<html lang="en"><head>
<meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1">
<title>Profile | Gramin Bank</title>
<link rel="stylesheet" href="css/style.css"><link rel="stylesheet" href="css/extra.css">
</head><body>
<%@ include file="/WEB-INF/jspf/nav.jspf" %>
<main class="wrap">
  <%@ include file="/WEB-INF/jspf/flash.jspf" %>
  <section class="grid">
    <div class="card"><h3>My profile</h3>
      <p class="muted">Name</p><p><%= PasswordUtil.esc(me.fullName()) %></p>
      <p class="muted">Email</p><p><%= PasswordUtil.esc(me.email()) %></p>
      <p class="muted">Account number</p><p><%= acc == null ? "-" : acc.accountNo() %></p>
      <p class="muted">Account status</p><p><%= acc != null && acc.frozen() ? "FROZEN" : "ACTIVE" %></p>
    </div>
    <form class="card" method="post" action="profile"><%@ include file="/WEB-INF/jspf/csrf.jspf" %><h3>Change password</h3>
      <label>Current password</label><input type="password" name="current" required>
      <label>New password (min 6)</label><input type="password" name="next" minlength="6" required>
      <label>Confirm new password</label><input type="password" name="confirm" minlength="6" required>
      <button class="btn">Update password</button>
    </form>
  </section>
</main></body></html>
