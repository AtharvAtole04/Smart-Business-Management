<%@ include file="header.jspf" %>
<a href="${base}">← Users</a>
<h1 class="mt-4">Login history</h1>
<p class="text-secondary">Up to 50 recent events for <strong><c:out value="${account.email}"/></strong></p>
<div class="panel table-responsive">
<table class="table mb-0">
<thead><tr><th>Time</th><th>Event</th><th>IP address</th></tr></thead>
<tbody>
<c:forEach items="${events}" var="event">
<tr>
    <td><fmt:formatDate value="${event.created_at}" pattern="dd MMM yyyy, HH:mm:ss"/></td>
    <td><c:out value="${event.action}"/></td>
    <td><c:out value="${event.ip_address}" default="—"/></td>
</tr>
</c:forEach>
<c:if test="${empty events}"><tr><td colspan="3">No sign-in activity recorded.</td></tr></c:if>
</tbody></table></div></main></body></html>
