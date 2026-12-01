<%@ page contentType="text/html;charset=UTF-8" %>
<%@ page import="com.bank.model.*, com.bank.util.PasswordUtil, java.util.List" %>
<%
  List<AdminRow> users = (List<AdminRow>) request.getAttribute("users");
  List<AdminTxn> recent = (List<AdminTxn>) request.getAttribute("recent");
  List<AdminLoan> pendingLoans = (List<AdminLoan>) request.getAttribute("pendingLoans");
  List<AuditRow> audit = (List<AuditRow>) request.getAttribute("audit");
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

  <section class="card"><h3>Pending loan applications (<%= pendingLoans.size() %>)</h3>
    <div class="table-scroll"><table>
      <tr><th>#</th><th>Customer</th><th>A/C No</th><th>Amount</th><th>Rate</th><th>Months</th><th>EMI</th><th>Applied on</th><th></th></tr>
      <% for (AdminLoan l : pendingLoans) { %>
      <tr><td><%= l.id() %></td><td><%= PasswordUtil.esc(l.name()) %></td><td><%= l.accountNo() %></td>
          <td>&#8377; <%= l.amount() %></td><td><%= l.rate() %>%</td><td><%= l.months() %></td><td>&#8377; <%= l.emi() %></td><td><%= l.appliedOn() %></td>
          <td class="btn-row">
            <form method="post" action="admin"><%@ include file="/WEB-INF/jspf/csrf.jspf" %>
              <input type="hidden" name="op" value="loan"><input type="hidden" name="loanId" value="<%= l.id() %>">
              <input type="hidden" name="decision" value="approve"><button class="btn small">Approve</button></form>
            <form method="post" action="admin"><%@ include file="/WEB-INF/jspf/csrf.jspf" %>
              <input type="hidden" name="op" value="loan"><input type="hidden" name="loanId" value="<%= l.id() %>">
              <input type="hidden" name="decision" value="reject"><button class="btn small danger">Reject</button></form>
          </td></tr>
      <% } %>
      <% if (pendingLoans.isEmpty()) { %><tr><td colspan="9" class="muted">No pending applications.</td></tr><% } %>
    </table></div>
  </section>

  <section class="card"><h3>All users</h3>
    <div class="table-scroll"><table>
      <tr><th>ID</th><th>Name</th><th>Email</th><th>Role</th><th>A/C No</th><th>Balance</th><th>Status</th><th></th></tr>
      <% for (AdminRow r : users) { boolean hasAcc = r.accountNo() != null; boolean fr = "FROZEN".equals(r.status()); %>
      <tr><td><%= r.userId() %></td><td><%= PasswordUtil.esc(r.name()) %></td><td><%= PasswordUtil.esc(r.email()) %></td>
          <td><%= r.role() %></td><td><%= hasAcc ? r.accountNo() : "-" %></td>
          <td><%= hasAcc ? "&#8377; " + r.balance() : "-" %></td><td><%= hasAcc ? r.status() : "-" %></td>
          <td><% if (hasAcc) { %>
            <form method="post" action="admin"><%@ include file="/WEB-INF/jspf/csrf.jspf" %>
              <input type="hidden" name="op" value="freeze">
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

  <section class="card"><h3>Audit log (latest 20)</h3>
    <div class="table-scroll"><table>
      <tr><th>Time</th><th>Who</th><th>Action</th><th>Details</th></tr>
      <% for (AuditRow a : audit) { %>
      <tr><td><%= a.createdAt() %></td><td><%= PasswordUtil.esc(a.actor()) %></td><td><%= a.action() %></td><td><%= PasswordUtil.esc(a.details()) %></td></tr>
      <% } %>
      <% if (audit.isEmpty()) { %><tr><td colspan="4" class="muted">Nothing logged yet.</td></tr><% } %>
    </table></div>
  </section>
</main></body></html>
