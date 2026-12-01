<%@ page contentType="text/html;charset=UTF-8" %>
<%@ page import="com.bank.model.*, com.bank.util.PasswordUtil, java.util.List, java.math.BigDecimal, java.math.RoundingMode" %>
<%
  Account acc = (Account) request.getAttribute("account");
  List<Txn> history = (List<Txn>) request.getAttribute("history");
  BigDecimal totalIn = (BigDecimal) request.getAttribute("totalIn");
  BigDecimal totalOut = (BigDecimal) request.getAttribute("totalOut");
  BigDecimal biggest = totalIn.max(totalOut);
  int inPct = biggest.signum() == 0 ? 0 : totalIn.multiply(BigDecimal.valueOf(100)).divide(biggest, 0, RoundingMode.HALF_UP).intValue();
  int outPct = biggest.signum() == 0 ? 0 : totalOut.multiply(BigDecimal.valueOf(100)).divide(biggest, 0, RoundingMode.HALF_UP).intValue();
%>
<!DOCTYPE html>
<html lang="en"><head>
<meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1">
<title>Dashboard | Gramin Bank</title>
<link rel="stylesheet" href="css/style.css"><link rel="stylesheet" href="css/extra.css">
</head><body>
<%@ include file="/WEB-INF/jspf/nav.jspf" %>
<main class="wrap">
  <%@ include file="/WEB-INF/jspf/flash.jspf" %>

  <section class="card balance">
    <p class="muted">Available balance <% if (acc.frozen()) { %><span class="badge frozen">Account frozen</span><% } %></p>
    <h2>&#8377; <%= acc.balance() %></h2>
    <p class="muted">A/C No: <%= acc.accountNo() %></p>
  </section>

  <section class="grid">
    <form class="card" method="post" action="transaction"><h3>Deposit</h3>
      <input type="hidden" name="action" value="deposit">
      <input type="number" name="amount" step="0.01" min="0.01" placeholder="Amount" required><button class="btn">Deposit</button></form>
    <form class="card" method="post" action="transaction"
          onsubmit="return confirm('Withdraw Rs. ' + this.amount.value + ' from your account?');"><h3>Withdraw</h3>
      <input type="hidden" name="action" value="withdraw">
      <input type="number" name="amount" step="0.01" min="0.01" placeholder="Amount" required><button class="btn">Withdraw</button></form>
    <form class="card" method="post" action="transaction"
          onsubmit="return confirm('Send Rs. ' + this.amount.value + ' to account ' + this.to.value + '?');"><h3>Transfer</h3>
      <input type="hidden" name="action" value="transfer">
      <input name="to" placeholder="Receiver A/C No" required>
      <input type="number" name="amount" step="0.01" min="0.01" placeholder="Amount" required><button class="btn">Send</button></form>
  </section>

  <section class="card"><h3>Money in vs out</h3>
    <div class="bar-row"><span class="bar-label">In</span>
      <div class="bar"><div class="fill in" style="width:<%= inPct %>%"></div></div><b>&#8377; <%= totalIn %></b></div>
    <div class="bar-row"><span class="bar-label">Out</span>
      <div class="bar"><div class="fill out" style="width:<%= outPct %>%"></div></div><b>&#8377; <%= totalOut %></b></div>
  </section>

  <section class="card"><h3>Recent transactions
      <span class="actions"><a href="transactions">View all</a><a href="statement">CSV</a><a href="statement?format=pdf">PDF</a></span></h3>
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
