<%@ page contentType="text/html;charset=UTF-8" %>
<%@ page import="com.bank.model.*, com.bank.util.PasswordUtil, java.util.List" %>
<%
  List<Txn> items = (List<Txn>) request.getAttribute("items");
  int total = (Integer) request.getAttribute("total");
  int pageNo = (Integer) request.getAttribute("page");
  int pages = (Integer) request.getAttribute("pages");
  String fType = (String) request.getAttribute("fType");
  String fFrom = (String) request.getAttribute("fFrom");
  String fTo = (String) request.getAttribute("fTo");
  String qs = (String) request.getAttribute("qs");
  String[] types = {"", "DEPOSIT", "WITHDRAW", "TRANSFER_IN", "TRANSFER_OUT"};
  String[] labels = {"All types", "Deposit", "Withdraw", "Transfer in", "Transfer out"};
%>
<!DOCTYPE html>
<html lang="en"><head>
<meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1">
<title>Transactions | Gramin Bank</title>
<link rel="stylesheet" href="css/style.css"><link rel="stylesheet" href="css/extra.css">
</head><body>
<%@ include file="/WEB-INF/jspf/nav.jspf" %>
<main class="wrap">
  <%@ include file="/WEB-INF/jspf/flash.jspf" %>
  <section class="card"><h3>Filter transactions</h3>
    <form method="get" action="transactions" class="row-form">
      <div><label>Type</label>
        <select name="type">
          <% for (int i = 0; i < types.length; i++) { %>
          <option value="<%= types[i] %>" <%= types[i].equals(fType) ? "selected" : "" %>><%= labels[i] %></option>
          <% } %>
        </select></div>
      <div><label>From</label><input type="date" name="from" value="<%= PasswordUtil.esc(fFrom) %>"></div>
      <div><label>To</label><input type="date" name="to" value="<%= PasswordUtil.esc(fTo) %>"></div>
      <div><button class="btn small">Apply</button></div>
      <div><a class="btn small ghost" href="transactions">Reset</a></div>
    </form>
  </section>

  <section class="card"><h3>History <span class="muted">(<%= total %> found)</span></h3>
    <div class="table-scroll"><table>
      <tr><th>Date</th><th>Type</th><th>Details</th><th>Amount</th></tr>
      <% for (Txn t : items) { boolean in = t.type().equals("DEPOSIT") || t.type().equals("TRANSFER_IN"); %>
      <tr><td><%= t.createdAt() %></td><td><%= t.type() %></td><td><%= PasswordUtil.esc(t.description()) %></td>
          <td class="<%= in ? "cr" : "dr" %>"><%= in ? "+" : "-" %><%= t.amount() %></td></tr>
      <% } %>
      <% if (items.isEmpty()) { %><tr><td colspan="4" class="muted">No transactions found.</td></tr><% } %>
    </table></div>
    <div class="pager">
      <% if (pageNo > 1) { %><a href="transactions?page=<%= pageNo - 1 %><%= PasswordUtil.esc(qs) %>">&laquo; Prev</a><% } %>
      <span>Page <%= pageNo %> of <%= pages %></span>
      <% if (pageNo < pages) { %><a href="transactions?page=<%= pageNo + 1 %><%= PasswordUtil.esc(qs) %>">Next &raquo;</a><% } %>
    </div>
  </section>
</main></body></html>
