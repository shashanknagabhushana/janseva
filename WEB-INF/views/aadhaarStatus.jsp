<%@ include file="/WEB-INF/views/fragments/taglibs.jspf" %>
<c:set var="pageTitle" value="Aadhaar Status | JanSEVA"/>
<c:set var="pageSubtitle" value="Aadhaar Verification Status"/>
<%@ include file="/WEB-INF/views/fragments/htmlHead.jspf" %>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>
<%@ include file="/WEB-INF/views/fragments/beneficiarySidebar.jspf" %>

<div class="card">
    <h2>Aadhaar Verification Status</h2>
    <%@ include file="/WEB-INF/views/fragments/messages.jspf" %>
    <c:choose>
        <c:when test="${not empty aadhaar}">
            <div class="table-wrap">
                <table class="data-table">
                    <tr>
                        <th>Aadhaar Number</th>
                        <td><c:out value="${aadhaar.aadhaarNo}"/></td>
                    </tr>
                    <tr>
                        <th>Uploaded File</th>
                        <td>
                            <c:choose>
                                <c:when test="${not empty aadhaar.aadhaarFile}">
                                    <a class="link-accent" target="_blank"
                                       href="${pageContext.request.contextPath}/files/aadhaar/${aadhaar.verificationId}">View Document</a>
                                </c:when>
                                <c:otherwise>Not uploaded</c:otherwise>
                            </c:choose>
                        </td>
                    </tr>
                    <tr>
                        <th>Verification Status</th>
                        <td>
                            <span class="badge badge-${fn:toLowerCase(aadhaar.verificationStatus)}">
                                <c:out value="${aadhaar.verificationStatus}"/>
                            </span>
                        </td>
                    </tr>
                    <tr>
                        <th>Verified Date</th>
                        <td><c:out value="${empty aadhaar.verifiedDate ? 'Pending' : aadhaar.verifiedDate}"/></td>
                    </tr>
                </table>
            </div>
        </c:when>
        <c:otherwise>
            <div class="empty">No Aadhaar Uploaded</div>
            <div class="form-actions">
                <a class="btn" href="${pageContext.request.contextPath}/beneficiary/aadhaar">Upload Aadhaar</a>
            </div>
        </c:otherwise>
    </c:choose>
</div>

<%@ include file="/WEB-INF/views/fragments/closeMain.jspf" %>
<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
