<%@ include file="/WEB-INF/views/fragments/taglibs.jspf" %>
<c:set var="pageTitle" value="e-KYC Status | JanSEVA"/>
<c:set var="pageSubtitle" value="e-KYC Verification Status"/>
<%@ include file="/WEB-INF/views/fragments/htmlHead.jspf" %>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>
<%@ include file="/WEB-INF/views/fragments/beneficiarySidebar.jspf" %>

<div class="card">
    <h2>e-KYC Verification Status</h2>
    <%@ include file="/WEB-INF/views/fragments/messages.jspf" %>
    <c:choose>
        <c:when test="${not empty ekyc}">
            <div class="table-wrap">
                <table class="data-table">
                    <tr>
                        <th>Uploaded Photo</th>
                        <td>
                            <c:choose>
                                <c:when test="${not empty ekyc.photoFile}">
                                    <a class="link-accent" target="_blank"
                                       href="${pageContext.request.contextPath}/files/ekyc/${ekyc.ekycId}">View Photo</a>
                                </c:when>
                                <c:otherwise>Not uploaded</c:otherwise>
                            </c:choose>
                        </td>
                    </tr>
                    <tr>
                        <th>Status</th>
                        <td>
                            <span class="badge badge-${fn:toLowerCase(ekyc.status)}">
                                <c:out value="${ekyc.status}"/>
                            </span>
                        </td>
                    </tr>
                    <tr>
                        <th>Submitted Date</th>
                        <td><c:out value="${ekyc.submittedDate}"/></td>
                    </tr>
                    <tr>
                        <th>Verified Date</th>
                        <td><c:out value="${empty ekyc.verifiedDate ? 'Pending' : ekyc.verifiedDate}"/></td>
                    </tr>
                </table>
            </div>
        </c:when>
        <c:otherwise>
            <div class="empty">No e-KYC Photograph Uploaded</div>
            <div class="form-actions">
                <a class="btn" href="${pageContext.request.contextPath}/beneficiary/ekyc">Upload Photo</a>
            </div>
        </c:otherwise>
    </c:choose>
</div>

<%@ include file="/WEB-INF/views/fragments/closeMain.jspf" %>
<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
