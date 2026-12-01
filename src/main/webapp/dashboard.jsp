<%@ page contentType="text/html;charset=UTF-8" %>
<%@ page import="com.bank.model.*, com.bank.util.*, java.util.List, java.math.BigDecimal" %>
<%
  Account acc = (Account) request.getAttribute("account");
  List<Txn> history = (List<Txn>) request.getAttribute("history");
  List<MonthStat> months = (List<MonthStat>) request.getAttribute("months");
  List<Beneficiary> bens = (List<Beneficiary>) request.getAttribute("bens");
  BigDecimal totalIn = (BigDecimal) request.getAttribute("totalIn");
  BigDecimal totalOut = (BigDecimal) request.getAttribute("totalOut");
  BigDecimal biggest = totalIn.max(totalOut);
  BigDecimal monthMax = BigDecimal.ZERO;
  for (MonthStat m : months) { monthMax = monthMax.max(m.moneyIn()).max(m.moneyOut()); }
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
    <form class="card" method="post" action="transaction"><%@ include file="/WEB-INF/jspf/csrf.jspf" %><h3>Deposit</h3>
      <input type="hidden" name="action" value="deposit">
      <input type="number" name="amount" step="0.01" min="0.01" placeholder="Amount" required><button class="btn">Deposit</button></form>
    <form class="card" method="post" action="transaction"
          onsubmit="return confirm('Withdraw Rs. ' + this.amount.value + ' from your account?');"><%@ include file="/WEB-INF/jspf/csrf.jspf" %><h3>Withdraw</h3>
      <input type="hidden" name="action" value="withdraw">
      <input type="number" name="amount" step="0.01" min="0.01" placeholder="Amount" required><button class="btn">Withdraw</button></form>
    <form class="card" method="post" action="transaction"
          onsubmit="return confirm('Send Rs. ' + this.amount.value + ' to account ' + this.to.value + '?');"><%@ include file="/WEB-INF/jspf/csrf.jspf" %><h3>Transfer</h3>
      <input type="hidden" name="action" value="transfer">
      <% if (!bens.isEmpty()) { %>
      <select onchange="var t=document.getElementById('toAcc');t.value=this.value;t.dispatchEvent(new Event('blur'));">
        <option value="">Saved beneficiaries</option>
        <% for (Beneficiary b : bens) { %><option value="<%= b.accountNo() %>"><%= PasswordUtil.esc(b.nickname()) %> (<%= b.accountNo() %>)</option><% } %>
      </select>
      <% } %>
      <input name="to" id="toAcc" placeholder="Receiver A/C No" autocomplete="off" required>
      <div class="muted receiver" id="toName"></div>
      <input type="number" name="amount" step="0.01" min="0.01" placeholder="Amount" required><button class="btn">Send</button></form>
  </section>

  <section class="grid two">
    <div class="card"><h3>Money in vs out</h3>
      <div class="bar-row"><span class="bar-label">In</span>
        <div class="bar"><div class="fill in" style="width:<%= ChartUtil.percent(totalIn, biggest) %>%"></div></div><b>&#8377; <%= totalIn %></b></div>
      <div class="bar-row"><span class="bar-label">Out</span>
        <div class="bar"><div class="fill out" style="width:<%= ChartUtil.percent(totalOut, biggest) %>%"></div></div><b>&#8377; <%= totalOut %></b></div>
    </div>
    <div class="card"><h3>Last 6 months</h3>
      <% if (months.isEmpty()) { %><p class="muted">No transactions yet.</p><% } else { %>
      <div class="vchart">
        <% for (MonthStat m : months) { %>
        <div class="vcol"><div class="vbars">
            <div class="vbar in" style="height:<%= ChartUtil.percent(m.moneyIn(), monthMax) %>%" title="In: <%= m.moneyIn() %>"></div>
            <div class="vbar out" style="height:<%= ChartUtil.percent(m.moneyOut(), monthMax) %>%" title="Out: <%= m.moneyOut() %>"></div>
          </div><span><%= ChartUtil.monthLabel(m.month()) %></span></div>
        <% } %>
      </div>
      <p class="muted"><span class="dot in"></span> In &nbsp; <span class="dot out"></span> Out</p>
      <% } %>
    </div>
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
</main>
<script>
(function () {
  var inp = document.getElementById('toAcc'), out = document.getElementById('toName');
  inp.addEventListener('blur', function () {
    var v = inp.value.trim();
    out.textContent = '';
    if (!v) return;
    fetch('lookup?acc=' + encodeURIComponent(v), { credentials: 'same-origin' })
      .then(function (r) { return r.text(); })
      .then(function (t) {
        if (t.indexOf('OK|') === 0) out.textContent = 'Account holder: ' + t.substring(3);
        else if (t === 'SELF') out.textContent = 'This is your own account.';
        else out.textContent = 'No account found with this number.';
      }).catch(function () {});
  });
})();
</script>
</body></html>
