<%@ page contentType="text/html;charset=UTF-8" %>
<%@ page import="com.bank.model.*, java.util.List" %>
<% List<Loan> loans = (List<Loan>) request.getAttribute("loans"); %>
<!DOCTYPE html>
<html lang="en"><head>
<meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1">
<title>Loans | Gramin Bank</title>
<link rel="stylesheet" href="css/style.css"><link rel="stylesheet" href="css/extra.css">
</head><body>
<%@ include file="/WEB-INF/jspf/nav.jspf" %>
<main class="wrap">
  <%@ include file="/WEB-INF/jspf/flash.jspf" %>
  <section class="card"><h3>Apply for a loan</h3>
    <p class="muted">Up to &#8377; 5,00,000 for 3 to 60 months. Rate: 10.5% (up to 12 months), 11.5% (up to 36 months), 12.5% (longer).
       The bank reviews every application. Approved money is added to your account.
       Want to check the EMI first? Use the <a href="emi">EMI calculator</a>.</p>
    <form method="post" action="loans" class="row-form"
          onsubmit="return confirm('Apply for a loan of Rs. ' + this.amount.value + ' for ' + this.months.value + ' months?');">
      <%@ include file="/WEB-INF/jspf/csrf.jspf" %>
      <div><label>Loan amount (&#8377;)</label><input type="number" name="amount" step="0.01" min="1" max="500000" required></div>
      <div><label>Months</label><input type="number" name="months" min="3" max="60" value="12" required></div>
      <div><button class="btn small">Apply</button></div>
    </form>
  </section>

  <section class="card"><h3>My loan applications</h3>
    <div class="table-scroll"><table>
      <tr><th>#</th><th>Applied on</th><th>Amount</th><th>Rate</th><th>Months</th><th>EMI</th><th>Status</th></tr>
      <% for (Loan l : loans) { %>
      <tr><td><%= l.id() %></td><td><%= l.appliedOn() %></td><td>&#8377; <%= l.amount() %></td><td><%= l.rate() %>%</td>
          <td><%= l.months() %></td><td>&#8377; <%= l.emi() %></td><td><%= l.status() %></td></tr>
      <% } %>
      <% if (loans.isEmpty()) { %><tr><td colspan="7" class="muted">No applications yet.</td></tr><% } %>
    </table></div>
  </section>
</main></body></html>
