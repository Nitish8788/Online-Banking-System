<%@ page contentType="text/html;charset=UTF-8" %>
<%@ page import="com.bank.model.*, com.bank.util.PasswordUtil, java.util.List" %>
<%
  User user = (User) session.getAttribute("user");
  Account acc = (Account) request.getAttribute("account");
  List<Txn> history = (List<Txn>) request.getAttribute("history");
  String ok = (String) session.getAttribute("flash"), err = (String) session.getAttribute("flashError");
  session.removeAttribute("flash"); session.removeAttribute("flashError");
%>
<!DOCTYPE html>
<html lang="en"><head>
<meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1">
<title>Dashboard | Gramin Bank</title><link rel="stylesheet" href="css/style.css">
</head><body>
<header class="nav"><strong>Gramin Bank</strong><span>Hi, <%= PasswordUtil.esc(user.fullName()) %> · <a href="logout">Logout</a></span></header>
<main class="wrap">
  <% if (ok != null) { %><div class="alert ok"><%= PasswordUtil.esc(ok) %></div><% } %>
  <% if (err != null) { %><div class="alert err"><%= PasswordUtil.esc(err) %></div><% } %>

  <section class="card balance">
    <p class="muted">Available balance</p>
    <h2>₹ <%= acc.balance() %></h2>
    <p class="muted">A/C No: <%= acc.accountNo() %></p>
  </section>

  <section class="grid">
    <form class="card" method="post" action="transaction"><h3>Deposit</h3>
      <input type="hidden" name="action" value="deposit">
      <input type="number" name="amount" step="0.01" min="0.01" placeholder="Amount" required><button class="btn">Deposit</button></form>
    <form class="card" method="post" action="transaction"><h3>Withdraw</h3>
      <input type="hidden" name="action" value="withdraw">
      <input type="number" name="amount" step="0.01" min="0.01" placeholder="Amount" required><button class="btn">Withdraw</button></form>
    <form class="card" method="post" action="transaction"><h3>Transfer</h3>
      <input type="hidden" name="action" value="transfer">
      <input name="to" placeholder="Receiver A/C No" required>
      <input type="number" name="amount" step="0.01" min="0.01" placeholder="Amount" required><button class="btn">Send</button></form>
  </section>

  <section class="card"><h3>Recent transactions <a href="statement" style="float:right;font-size:.85rem;font-weight:500;color:#ffd966;text-decoration:none;border:1px solid #ffd966;padding:4px 10px;border-radius:8px">&#11015; Download CSV</a></h3>
    <div class="table-scroll"><table>
      <tr><th>Date</th><th>Type</th><th>Details</th><th>Amount</th></tr>
      <% for (Txn t : history) { boolean in = t.type().equals("DEPOSIT") || t.type().equals("TRANSFER_IN"); %>
      <tr><td><%= t.createdAt() %></td><td><%= t.type() %></td><td><%= PasswordUtil.esc(t.description()) %></td>
          <td class="<%= in ? "cr" : "dr" %>"><%= in ? "+" : "-" %><%= t.amount() %></td></tr>
      <% } %>
      <% if (history.isEmpty()) { %><tr><td colspan="4" class="muted">No transactions yet.</td></tr><% } %>
    </table></div>
  </section>
</main></body></html>
