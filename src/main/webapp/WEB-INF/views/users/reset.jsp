<%@ include file="header.jspf" %>
<section class="narrow">
<a href="${base}">← Users</a>
<h1 class="my-4">Reset password</h1>
<form class="panel p-4" method="post" action="${base}/reset">
    <input type="hidden" name="_csrf" value="${_csrf.token}">
    <input type="hidden" name="id" value="${account.user_id}">
    <p><strong><c:out value="${account.email}"/></strong> will need to sign in again on all devices.</p>
    <%@ include file="password.jspf" %>
    <button class="btn btn-primary">Reset password</button>
    <a class="btn btn-link" href="${base}">Cancel</a>
</form>
</section></main></body></html>
