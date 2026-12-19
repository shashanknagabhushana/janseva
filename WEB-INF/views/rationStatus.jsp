<%@ include file="/WEB-INF/views/fragments/taglibs.jspf" %>
<c:set var="pageTitle" value="Ration Card Status | JanSEVA"/>
<c:set var="pageSubtitle" value="Digital Ration Card Application Status"/>
<%@ include file="/WEB-INF/views/fragments/htmlHead.jspf" %>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>
<%@ include file="/WEB-INF/views/fragments/beneficiarySidebar.jspf" %>

<div class="card">
    <h2>Ration Card Application Status</h2>
    <%@ include file="/WEB-INF/views/fragments/messages.jspf" %>
    <c:choose>
        <c:when test="${not empty ration}">
            <div class="table-wrap">
                <table class="data-table">
                    <tr><th>Application ID</th><td><c:out value="${ration.applicationId}"/></td></tr>
                    <tr><th>Card Type</th><td><c:out value="${ration.cardType}"/></td></tr>
                    <tr><th>Family Count</th><td><c:out value="${ration.familyCount}"/></td></tr>
                    <tr><th>Annual Income</th><td>&#8377; <c:out value="${ration.annualIncome}"/></td></tr>
                    <tr>
                        <th>Status</th>
                        <td>
                            <span class="badge badge-${fn:toLowerCase(ration.status)}">
                                <c:out value="${ration.status}"/>
                            </span>
                        </td>
                    </tr>
                    <tr>
                        <th>Ration Card Number</th>
                        <td><c:out value="${empty ration.rationCardNo ? 'Not Generated Yet' : ration.rationCardNo}"/></td>
                    </tr>
                    <tr><th>Application Date</th><td><c:out value="${ration.applicationDate}"/></td></tr>
                    <tr><th>Approved Date</th><td><c:out value="${empty ration.approvedDate ? 'Pending' : ration.approvedDate}"/></td></tr>
                </table>
            </div>
        </c:when>
        <c:otherwise>
            <div class="empty">No Application Submitted</div>
            <div class="form-actions">
                <a class="btn" href="${pageContext.request.contextPath}/beneficiary/ration-card">Apply Now</a>
            </div>
        </c:otherwise>
    </c:choose>
</div>

<%@ include file="/WEB-INF/views/fragments/closeMain.jspf" %>
<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
