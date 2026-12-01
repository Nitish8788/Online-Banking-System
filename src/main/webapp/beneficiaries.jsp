<%@ page contentType="text/html;charset=UTF-8" %>
<%@ page import="com.bank.model.*, com.bank.util.PasswordUtil, com.bank.util.NameUtil, java.util.List" %>
<% List<Beneficiary> bens = (List<Beneficiary>) request.getAttribute("bens"); %>
<!DOCTYPE html>
<html lang="en"><head>
<meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1">
<title>Beneficiaries | Gramin Bank</title>
<link rel="stylesheet" href="css/style.css"><link rel="stylesheet" href="css/extra.css">
</head><body>
<%@ include file="/WEB-INF/jspf/nav.jspf" %>
<main class="wrap">
  <%@ include file="/WEB-INF/jspf/flash.jspf" %>
  <section class="card"><h3>Save a beneficiary</h3>
    <p class="muted">Saved people show up in the Transfer box on your dashboard.</p>
    <form method="post" action="beneficiaries" class="row-form">
      <%@ include file="/WEB-INF/jspf/csrf.jspf" %>
      <input type="hidden" name="action" value="add">
      <div><label>Nickname</label><input name="nickname" maxlength="60" required></div>
      <div><label>Account number</label><input name="accountNo" pattern="[0-9]{6,12}" required></div>
      <div><button class="btn small">Save</button></div>
    </form>
  </section>

  <section class="card"><h3>My beneficiaries</h3>
    <div class="table-scroll"><table>
      <tr><th>Nickname</th><th>Account number</th><th>Account holder</th><th></th></tr>
      <% for (Beneficiary b : bens) { %>
      <tr><td><%= PasswordUtil.esc(b.nickname()) %></td><td><%= b.accountNo() %></td><td><%= NameUtil.mask(b.holderName()) %></td>
          <td><form method="post" action="beneficiaries" onsubmit="return confirm('Remove this beneficiary?');">
            <%@ include file="/WEB-INF/jspf/csrf.jspf" %>
            <input type="hidden" name="action" value="delete"><input type="hidden" name="id" value="<%= b.id() %>">
            <button class="btn small danger">Remove</button></form></td></tr>
      <% } %>
      <% if (bens.isEmpty()) { %><tr><td colspan="4" class="muted">No beneficiaries saved yet.</td></tr><% } %>
    </table></div>
  </section>
</main></body></html>
