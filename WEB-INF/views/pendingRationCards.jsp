<%@ include file="/WEB-INF/views/fragments/taglibs.jspf" %>
<c:set var="pageTitle" value="Pending Ration Card Applications | JanSEVA"/>
<c:set var="pageSubtitle" value="Ration Card Application Approval"/>
<%@ include file="/WEB-INF/views/fragments/htmlHead.jspf" %>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>
<%@ include file="/WEB-INF/views/fragments/adminSidebar.jspf" %>

<div class="card">
    <h2>Pending Ration Card Applications</h2>
    <%@ include file="/WEB-INF/views/fragments/messages.jspf" %>
    <div class="table-wrap">
        <table class="data-table">
            <thead>
            <tr>
                <th>Application ID</th>
                <th>Beneficiary ID</th>
                <th>Beneficiary</th>
                <th>Card Type</th>
                <th>Family Count</th>
                <th>Annual Income</th>
                <th>Application Date</th>
                <th>Status</th>
                <th>Action</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="application" items="${applications}">
                <tr>
                    <td><c:out value="${application.applicationId}"/></td>
                    <td><c:out value="${application.beneficiaryId}"/></td>
                    <td><c:out value="${application.beneficiaryName}"/></td>
                    <td><c:out value="${application.cardType}"/></td>
                    <td><c:out value="${application.familyCount}"/></td>
                    <td>&#8377; <c:out value="${application.annualIncome}"/></td>
                    <td><c:out value="${application.applicationDate}"/></td>
                    <td>
                        <span class="badge badge-${fn:toLowerCase(application.status)}">
                            <c:out value="${application.status}"/>
                        </span>
                    </td>
                    <td>
                        <a class="btn btn-small"
                           href="${pageContext.request.contextPath}/admin/ration-cards/approve?id=${application.applicationId}">Approve</a>
                        <a class="btn btn-small btn-danger"
                           href="${pageContext.request.contextPath}/admin/ration-cards/reject?id=${application.applicationId}"
                           onclick="return confirm('Reject this ration card application?');">Reject</a>
                    </td>
                </tr>
            </c:forEach>
            <c:if test="${empty applications}">
                <tr><td colspan="9" class="empty">No Pending Applications</td></tr>
            </c:if>
            </tbody>
        </table>
    </div>
</div>

<%@ include file="/WEB-INF/views/fragments/closeMain.jspf" %>
<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
