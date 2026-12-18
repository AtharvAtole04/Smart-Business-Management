<%@ include file="header.jspf" %>
<c:set var="creating" value="${account.user_id == 0}"/>
<c:set var="self" value="${account.user_id == actor}"/>
<section class="narrow">
<a href="${base}">← Users</a>
<h1 class="my-4">${creating ? 'Add user' : 'Edit user'}</h1>
<form method="post" action="${base}/save" class="panel p-4">
    <input type="hidden" name="_csrf" value="${_csrf.token}">
    <input type="hidden" name="id" value="${account.user_id}">
    <label class="form-label" for="name">Full name</label>
    <input required id="name" name="name" maxlength="100" class="form-control mb-3" value="<c:out value='${account.full_name}'/>">
    <label class="form-label" for="email">Email address</label>
    <input required type="email" id="email" name="email" maxlength="150" class="form-control mb-3" value="<c:out value='${account.email}'/>" ${self ? 'readonly' : ''}>
    <label class="form-label" for="phone">Phone (optional)</label>
    <input type="tel" id="phone" name="phone" maxlength="15" class="form-control mb-3" value="<c:out value='${account.phone}'/>">
    <label class="form-label" for="role">Role</label>
    <select class="form-select mb-3" id="role" name="role" ${self ? 'disabled' : ''}>
        <c:forEach items="${roles}" var="r"><option ${account.role_name == r ? 'selected' : ''}>${r}</option></c:forEach>
    </select>
    <c:choose>
        <c:when test="${self}"><input type="hidden" name="role" value="OWNER"><p>Your own email and role are protected.</p></c:when>
        <c:otherwise><p class="form-text">Owners can manage all accounts and inventory. Employees and accountants can view inventory.</p></c:otherwise>
    </c:choose>
    <c:if test="${creating}"><%@ include file="password.jspf" %></c:if>
    <button class="btn btn-primary">${creating ? 'Create account' : 'Save changes'}</button>
    <a class="btn btn-link" href="${base}">Cancel</a>
</form>
</section></main></body></html>
