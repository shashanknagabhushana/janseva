<%@ include file="/WEB-INF/views/fragments/taglibs.jspf" %>
<c:set var="pageTitle" value="Pending Delivery Agents | JanSEVA"/>
<c:set var="pageSubtitle" value="Delivery Agent Approval Portal"/>
<%@ include file="/WEB-INF/views/fragments/htmlHead.jspf" %>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>
<%@ include file="/WEB-INF/views/fragments/adminSidebar.jspf" %>

<div class="card">
    <h2>Pending <c:out value="${roleLabel}"/> Approvals</h2>
    <%@ include file="/WEB-INF/views/fragments/messages.jspf" %>
    <div class="table-wrap">
        <table class="data-table">
            <thead>
            <tr>
                <th>User ID</th>
                <th>Name</th>
                <th>Email</th>
                <th>Mobile</th>
                <th>Registered On</th>
                <th>Status</th>
                <th>Action</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="user" items="${users}">
                <c:url var="approveUrl" value="/admin/users/approve">
                    <c:param name="email" value="${user.email}"/>
                </c:url>
                <c:url var="rejectUrl" value="/admin/users/reject">
                    <c:param name="email" value="${user.email}"/>
                </c:url>
                <tr>
                    <td><c:out value="${user.userId}"/></td>
                    <td><c:out value="${user.fullName}"/></td>
                    <td><c:out value="${user.email}"/></td>
                    <td><c:out value="${user.mobile}"/></td>
                    <td><c:out value="${user.createdAt}"/></td>
                    <td>
                        <span class="badge badge-${fn:toLowerCase(user.status)}">
                            <c:out value="${user.status}"/>
                        </span>
                    </td>
                    <td>
                        <a class="btn btn-small" href="${approveUrl}">Approve</a>
                        <a class="btn btn-small btn-danger" href="${rejectUrl}"
                           onclick="return confirm('Reject this registration?');">Reject</a>
                    </td>
                </tr>
            </c:forEach>
            <c:if test="${empty users}">
                <tr><td colspan="7" class="empty">No Pending <c:out value="${roleLabel}"/></td></tr>
            </c:if>
            </tbody>
        </table>
    </div>
</div>

<%@ include file="/WEB-INF/views/fragments/closeMain.jspf" %>
<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
