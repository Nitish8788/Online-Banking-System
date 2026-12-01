<%@ page contentType="text/html;charset=UTF-8" %>
<%@ page import="com.bank.model.*, com.bank.util.PasswordUtil, java.util.List" %>
<%
  List<AdminRow> users = (List<AdminRow>) request.getAttribute("users");
  List<AdminTxn> recent = (List<AdminTxn>) request.getAttribute("recent");
%>
<!DOCTYPE html>
<html lang="en"><head>
<meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1">
<title>Admin | Gramin Bank</title>
<link rel="stylesheet" href="css/style.css"><link rel="stylesheet" href="css/extra.css">
</head><body>
<%@ include file="/WEB-INF/jspf/nav.jspf" %>
<main class="wrap">
  <%@ include file="/WEB-INF/jspf/flash.jspf" %>
  <section class="grid">
    <div class="card"><p class="muted">Customers</p><h2><%= request.getAttribute("customers") %></h2></div>
    <div class="card"><p class="muted">Total money in bank</p><h2>&#8377; <%= request.getAttribute("totalBalance") %></h2></div>
    <div class="card"><p class="muted">Frozen accounts</p><h2><%= request.getAttribute("frozen") %></h2></div>
  </section>

  <section class="card"><h3>All users</h3>
    <div class="table-scroll"><table>
      <tr><th>ID</th><th>Name</th><th>Email</th><th>Role</th><th>A/C No</th><th>Balance</th><th>Status</th><th></th></tr>
      <% for (AdminRow r : users) { boolean hasAcc = r.accountNo() != null; boolean fr = "FROZEN".equals(r.status()); %>
      <tr><td><%= r.userId() %></td><td><%= PasswordUtil.esc(r.name()) %></td><td><%= PasswordUtil.esc(r.email()) %></td>
          <td><%= r.role() %></td><td><%= hasAcc ? r.accountNo() : "-" %></td>
          <td><%= hasAcc ? "&#8377; " + r.balance() : "-" %></td><td><%= hasAcc ? r.status() : "-" %></td>
          <td><% if (hasAcc) { %>
            <form method="post" action="admin">
              <input type="hidden" name="accountId" value="<%= r.accountId() %>">
              <input type="hidden" name="freeze" value="<%= fr ? "0" : "1" %>">
              <button class="btn small <%= fr ? "" : "danger" %>"><%= fr ? "Unfreeze" : "Freeze" %></button>
            </form>
          <% } %></td></tr>
      <% } %>
    </table></div>
  </section>

  <section class="card"><h3>Latest transactions (all accounts)</h3>
    <div class="table-scroll"><table>
      <tr><th>Date</th><th>A/C No</th><th>Type</th><th>Details</th><th>Amount</th></tr>
      <% for (AdminTxn t : recent) { %>
      <tr><td><%= t.createdAt() %></td><td><%= t.accountNo() %></td><td><%= t.type() %></td>
          <td><%= PasswordUtil.esc(t.description()) %></td><td>&#8377; <%= t.amount() %></td></tr>
      <% } %>
      <% if (recent.isEmpty()) { %><tr><td colspan="5" class="muted">No transactions yet.</td></tr><% } %>
    </table></div>
  </section>
</main></body></html>
