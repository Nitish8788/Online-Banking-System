<%@ page contentType="text/html;charset=UTF-8" %>
<%@ page import="com.bank.model.*, java.util.List" %>
<%
  Account acc = (Account) request.getAttribute("account");
  List<FixedDeposit> fds = (List<FixedDeposit>) request.getAttribute("fds");
%>
<!DOCTYPE html>
<html lang="en"><head>
<meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1">
<title>Fixed Deposit | Gramin Bank</title>
<link rel="stylesheet" href="css/style.css"><link rel="stylesheet" href="css/extra.css">
</head><body>
<%@ include file="/WEB-INF/jspf/nav.jspf" %>
<main class="wrap">
  <%@ include file="/WEB-INF/jspf/flash.jspf" %>
  <section class="card"><h3>Open a Fixed Deposit</h3>
    <p class="muted">Available balance: &#8377; <%= acc.balance() %> &middot; Interest is compounded quarterly.
       Closing before maturity returns only your principal.</p>
    <form method="post" action="fd" class="row-form"
          onsubmit="return confirm('Lock Rs. ' + this.amount.value + ' for ' + this.months.value + ' months?');">
      <%@ include file="/WEB-INF/jspf/csrf.jspf" %>
      <input type="hidden" name="action" value="create">
      <div><label>Amount</label><input type="number" name="amount" step="0.01" min="0.01" required></div>
      <div><label>Term</label>
        <select name="months">
          <option value="6">6 months (6.50%)</option>
          <option value="12" selected>12 months (7.00%)</option>
          <option value="24">24 months (7.25%)</option>
          <option value="36">36 months (7.50%)</option>
        </select></div>
      <div><button class="btn small">Open FD</button></div>
    </form>
  </section>

  <section class="card"><h3>My Fixed Deposits</h3>
    <div class="table-scroll"><table>
      <tr><th>#</th><th>Amount</th><th>Rate</th><th>Term</th><th>Maturity amount</th><th>Matures on</th><th>Status</th><th></th></tr>
      <% for (FixedDeposit f : fds) { boolean active = "ACTIVE".equals(f.status()); String msg = f.matured() ? "Collect this matured FD?" : "Close early? You will get only the principal, no interest."; %>
      <tr><td><%= f.id() %></td><td>&#8377; <%= f.amount() %></td><td><%= f.rate() %>%</td><td><%= f.months() %> m</td>
          <td>&#8377; <%= f.maturityAmount() %></td><td><%= f.maturesOn() %></td>
          <td><%= active ? (f.matured() ? "MATURED" : "ACTIVE") : "CLOSED" %></td>
          <td><% if (active) { %>
            <form method="post" action="fd" onsubmit="return confirm('<%= msg %>');">
              <%@ include file="/WEB-INF/jspf/csrf.jspf" %>
              <input type="hidden" name="action" value="close"><input type="hidden" name="id" value="<%= f.id() %>">
              <button class="btn small"><%= f.matured() ? "Collect" : "Close" %></button></form>
          <% } %></td></tr>
      <% } %>
      <% if (fds.isEmpty()) { %><tr><td colspan="8" class="muted">No fixed deposits yet.</td></tr><% } %>
    </table></div>
  </section>
</main></body></html>
