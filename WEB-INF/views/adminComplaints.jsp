<%@ include file="/WEB-INF/views/fragments/taglibs.jspf" %>
<c:set var="pageTitle" value="Complaint Management | JanSEVA"/>
<c:set var="pageSubtitle" value="Complaint Monitoring &amp; Resolution"/>
<%@ include file="/WEB-INF/views/fragments/htmlHead.jspf" %>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>
<%@ include file="/WEB-INF/views/fragments/adminSidebar.jspf" %>

<div class="card">
    <h2>Complaint Management</h2>
    <%@ include file="/WEB-INF/views/fragments/messages.jspf" %>
    <div class="table-wrap">
        <table class="data-table">
            <thead>
            <tr>
                <th>ID</th>
                <th>Beneficiary</th>
                <th>Subject</th>
                <th>Description</th>
                <th>Status</th>
                <th>Remarks</th>
                <th>Resolve</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="complaint" items="${complaints}">
                <tr>
                    <td><c:out value="${complaint.complaintId}"/></td>
                    <td><c:out value="${empty complaint.beneficiaryName ? complaint.beneficiaryId : complaint.beneficiaryName}"/></td>
                    <td><c:out value="${complaint.subject}"/></td>
                    <td><c:out value="${complaint.description}"/></td>
                    <td>
                        <span class="badge badge-${fn:toLowerCase(complaint.status)}">
                            <c:out value="${complaint.status}"/>
                        </span>
                    </td>
                    <td><c:out value="${empty complaint.adminRemarks ? 'Pending' : complaint.adminRemarks}"/></td>
                    <td>
                        <c:choose>
                            <c:when test="${complaint.status == 'PENDING'}">
                                <form action="${pageContext.request.contextPath}/admin/complaints/resolve" method="post">
                                    <input type="hidden" name="complaintId" value="${complaint.complaintId}">
                                    <input type="text" name="remarks" placeholder="Enter Remarks" maxlength="250" required>
                                    <button type="submit" class="btn btn-small">Resolve</button>
                                </form>
                            </c:when>
                            <c:otherwise>
                                <span class="form-hint">Resolved</span>
                            </c:otherwise>
                        </c:choose>
                    </td>
                </tr>
            </c:forEach>
            <c:if test="${empty complaints}">
                <tr><td colspan="7" class="empty">No Complaints Available</td></tr>
            </c:if>
            </tbody>
        </table>
    </div>
</div>

<%@ include file="/WEB-INF/views/fragments/closeMain.jspf" %>
<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
