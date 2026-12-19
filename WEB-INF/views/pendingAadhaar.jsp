<%@ include file="/WEB-INF/views/fragments/taglibs.jspf" %>
<c:set var="pageTitle" value="Pending Aadhaar Verification | JanSEVA"/>
<c:set var="pageSubtitle" value="Aadhaar Verification Management"/>
<%@ include file="/WEB-INF/views/fragments/htmlHead.jspf" %>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>
<%@ include file="/WEB-INF/views/fragments/adminSidebar.jspf" %>

<div class="card">
    <h2>Pending Aadhaar Verification Requests</h2>
    <%@ include file="/WEB-INF/views/fragments/messages.jspf" %>
    <div class="table-wrap">
        <table class="data-table">
            <thead>
            <tr>
                <th>ID</th>
                <th>Beneficiary ID</th>
                <th>Beneficiary</th>
                <th>Aadhaar Number</th>
                <th>Document</th>
                <th>Status</th>
                <th>Action</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="item" items="${pendingAadhaar}">
                <tr>
                    <td><c:out value="${item.verificationId}"/></td>
                    <td><c:out value="${item.beneficiaryId}"/></td>
                    <td><c:out value="${item.beneficiaryName}"/></td>
                    <td><c:out value="${item.aadhaarNo}"/></td>
                    <td>
                        <c:choose>
                            <c:when test="${not empty item.aadhaarFile}">
                                <a class="link-accent" target="_blank"
                                   href="${pageContext.request.contextPath}/files/aadhaar/${item.verificationId}">View File</a>
                            </c:when>
                            <c:otherwise>Not uploaded</c:otherwise>
                        </c:choose>
                    </td>
                    <td>
                        <span class="badge badge-${fn:toLowerCase(item.verificationStatus)}">
                            <c:out value="${item.verificationStatus}"/>
                        </span>
                    </td>
                    <td>
                        <a class="btn btn-small"
                           href="${pageContext.request.contextPath}/admin/aadhaar/approve?id=${item.verificationId}">Approve</a>
                        <a class="btn btn-small btn-danger"
                           href="${pageContext.request.contextPath}/admin/aadhaar/reject?id=${item.verificationId}"
                           onclick="return confirm('Reject this Aadhaar verification?');">Reject</a>
                    </td>
                </tr>
            </c:forEach>
            <c:if test="${empty pendingAadhaar}">
                <tr><td colspan="7" class="empty">No Pending Aadhaar Requests</td></tr>
            </c:if>
            </tbody>
        </table>
    </div>
</div>

<%@ include file="/WEB-INF/views/fragments/closeMain.jspf" %>
<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
