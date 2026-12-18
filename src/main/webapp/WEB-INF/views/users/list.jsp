<%@ include file="header.jspf" %>
<div class="d-flex justify-content-between align-items-center mb-4">
    <h1 class="mb-0">Users</h1>
    <a class="btn btn-primary" href="${base}/add">+ Add user</a>
</div>
<form class="row g-3 align-items-end mb-4" method="get" action="${base}" id="filters">
    <div class="col-md-5"><label class="form-label" for="q">Search users</label>
        <input class="form-control" type="search" id="q" name="q" placeholder="Name or email" value="<c:out value='${param.q}'/>">
    </div>
    <div class="col-md-3"><label class="form-label" for="role">Role</label>
        <select id="role" name="role" class="form-select">
            <option value="">All roles</option>
            <c:forEach items="${roles}" var="r"><option ${param.role == r ? 'selected' : ''}>${r}</option></c:forEach>
        </select>
    </div>
    <div class="col-md-2"><label class="form-label" for="state">Status</label>
        <select id="state" name="state" class="form-select">
            <option value="">All statuses</option>
            <option value="active" ${param.state == 'active' ? 'selected' : ''}>Active</option>
            <option value="inactive" ${param.state == 'inactive' ? 'selected' : ''}>Inactive</option>
        </select>
    </div>
    <div class="col-md-2"><button class="btn btn-dark">Apply</button><a class="btn btn-link" href="${base}">Clear</a></div>
</form>
<section class="panel overflow-hidden">
<div class="table-responsive">
<table class="table align-middle mb-0">
<thead><tr><th>User</th><th>Role</th><th>Status</th><th>Last sign-in</th><th>Actions</th></tr></thead>
<tbody>
<c:forEach items="${result.content}" var="u">
    <tr>
        <td><strong><c:out value="${u.full_name}"/></strong> ${actor == u.user_id ? '(you)' : ''}
            <div class="small text-secondary"><c:out value="${u.email}"/></div></td>
        <td class="small"><c:out value="${u.role_name}"/></td>
        <td><span class="badge rounded-pill ${u.status ? 'text-bg-success' : 'text-bg-secondary'}">${u.status ? 'Active' : 'Inactive'}</span></td>
        <td class="small"><fmt:formatDate value="${u.last_login}" pattern="dd MMM yyyy, HH:mm"/>${empty u.last_login ? 'Never' : ''}</td>
        <td><div class="d-flex flex-wrap gap-2">
            <a class="btn btn-sm btn-outline-primary" href="${base}/edit?id=${u.user_id}">Edit</a>
            <a class="btn btn-sm btn-outline-secondary" href="${base}/history?id=${u.user_id}">History</a>
            <a class="btn btn-sm btn-outline-secondary" href="${base}/reset?id=${u.user_id}">Reset password</a>
            <c:if test="${actor != u.user_id}">
                <form action="${base}/status" method="post" onsubmit="return confirm('Change access for this account?')">
                    <input type="hidden" name="_csrf" value="${_csrf.token}">
                    <input type="hidden" name="id" value="${u.user_id}">
                    <input type="hidden" name="active" value="${not u.status}">
                    <button class="btn btn-sm ${u.status ? 'btn-outline-danger' : 'btn-outline-success'}">${u.status ? 'Deactivate' : 'Activate'}</button>
                </form>
            </c:if>
        </div></td>
    </tr>
</c:forEach>
<c:if test="${empty result.content}"><tr><td colspan="5" class="text-center py-5">No matching users. <a href="${base}">Clear filters</a></td></tr></c:if>
</tbody></table>
</div>
<div class="p-3 border-top d-flex gap-2 align-items-center">
    <span class="me-auto small text-secondary">${result.startRecord}–${result.endRecord} of ${result.totalElements} users</span>
    <c:if test="${result.hasPrevious}"><button form="filters" name="page" value="${result.page-1}" class="btn btn-sm btn-outline-dark">Previous</button></c:if>
    <c:if test="${result.hasNext}"><button form="filters" name="page" value="${result.page+1}" class="btn btn-sm btn-outline-dark">Next</button></c:if>
</div>
</section>
</main></body></html>
