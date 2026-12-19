<%@ include file="/WEB-INF/views/fragments/taglibs.jspf" %>
<c:set var="pageTitle" value="Pending e-KYC Verification | JanSEVA"/>
<c:set var="pageSubtitle" value="e-KYC Verification Management"/>
<%@ include file="/WEB-INF/views/fragments/htmlHead.jspf" %>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>
<%@ include file="/WEB-INF/views/fragments/adminSidebar.jspf" %>

<div class="card">
    <h2>Pending e-KYC Requests</h2>
    <%@ include file="/WEB-INF/views/fragments/messages.jspf" %>
    <div class="table-wrap">
        <table class="data-table">
            <thead>
            <tr>
                <th>ID</th>
                <th>Beneficiary ID</th>
                <th>Beneficiary</th>
                <th>Photo</th>
                <th>Submitted</th>
                <th>Status</th>
                <th>Action</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="item" items="${pendingEkyc}">
                <tr>
                    <td><c:out value="${item.ekycId}"/></td>
                    <td><c:out value="${item.beneficiaryId}"/></td>
                    <td><c:out value="${item.beneficiaryName}"/></td>
                    <td>
                        <c:choose>
                            <c:when test="${not empty item.photoFile}">
                                <a class="link-accent" target="_blank"
                                   href="${pageContext.request.contextPath}/files/ekyc/${item.ekycId}">View Photo</a>
                            </c:when>
                            <c:otherwise>Not uploaded</c:otherwise>
                        </c:choose>
                    </td>
                    <td><c:out value="${item.submittedDate}"/></td>
                    <td>
                        <span class="badge badge-${fn:toLowerCase(item.status)}">
                            <c:out value="${item.status}"/>
                        </span>
                    </td>
                    <td>
                        <a class="btn btn-small"
                           href="${pageContext.request.contextPath}/admin/ekyc/approve?id=${item.ekycId}">Approve</a>
                        <a class="btn btn-small btn-danger"
                           href="${pageContext.request.contextPath}/admin/ekyc/reject?id=${item.ekycId}"
                           onclick="return confirm('Reject this e-KYC verification?');">Reject</a>
                    </td>
                </tr>
            </c:forEach>
            <c:if test="${empty pendingEkyc}">
                <tr><td colspan="7" class="empty">No Pending e-KYC Requests</td></tr>
            </c:if>
            </tbody>
        </table>
    </div>
</div>

<%@ include file="/WEB-INF/views/fragments/closeMain.jspf" %>
<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
