<%@ include file="/WEB-INF/views/fragments/taglibs.jspf" %>
<c:set var="pageTitle" value="My Complaints | JanSEVA"/>
<c:set var="pageSubtitle" value="Complaint Tracking Portal"/>
<%@ include file="/WEB-INF/views/fragments/htmlHead.jspf" %>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>
<%@ include file="/WEB-INF/views/fragments/beneficiarySidebar.jspf" %>

<div class="card">
    <h2>My Complaints</h2>
    <%@ include file="/WEB-INF/views/fragments/messages.jspf" %>
    <div class="form-actions">
        <a class="btn" href="${pageContext.request.contextPath}/beneficiary/complaints/new">Raise Complaint</a>
    </div>
    <div class="table-wrap">
        <table class="data-table">
            <thead>
            <tr>
                <th>ID</th>
                <th>Subject</th>
                <th>Description</th>
                <th>Status</th>
                <th>Remarks</th>
                <th>Complaint Date</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="complaint" items="${complaints}">
                <tr>
                    <td><c:out value="${complaint.complaintId}"/></td>
                    <td><c:out value="${complaint.subject}"/></td>
                    <td><c:out value="${complaint.description}"/></td>
                    <td>
                        <span class="badge badge-${fn:toLowerCase(complaint.status)}">
                            <c:out value="${complaint.status}"/>
                        </span>
                    </td>
                    <td><c:out value="${empty complaint.adminRemarks ? 'Pending' : complaint.adminRemarks}"/></td>
                    <td><c:out value="${complaint.complaintDate}"/></td>
                </tr>
            </c:forEach>
            <c:if test="${empty complaints}">
                <tr><td colspan="6" class="empty">No Complaints Submitted</td></tr>
            </c:if>
            </tbody>
        </table>
    </div>
</div>

<%@ include file="/WEB-INF/views/fragments/closeMain.jspf" %>
<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
