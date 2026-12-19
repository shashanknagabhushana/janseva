<%@ include file="/WEB-INF/views/fragments/taglibs.jspf" %>
<c:set var="pageTitle" value="Ratings Report | JanSEVA"/>
<c:set var="pageSubtitle" value="Ratings &amp; Feedback Analytics Report"/>
<%@ include file="/WEB-INF/views/fragments/htmlHead.jspf" %>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>
<%@ include file="/WEB-INF/views/fragments/adminSidebar.jspf" %>

<div class="card">
    <h2>Ratings Report</h2>
    <%@ include file="/WEB-INF/views/fragments/messages.jspf" %>
    <div class="table-wrap">
        <table class="data-table">
            <thead>
            <tr>
                <th>ID</th>
                <th>Beneficiary</th>
                <th>Type</th>
                <th>Target ID</th>
                <th>Rating</th>
                <th>Feedback</th>
                <th>Date</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="rating" items="${ratings}">
                <tr>
                    <td><c:out value="${rating.ratingId}"/></td>
                    <td><c:out value="${empty rating.beneficiaryName ? rating.beneficiaryId : rating.beneficiaryName}"/></td>
                    <td><c:out value="${rating.targetType}"/></td>
                    <td><c:out value="${rating.targetId}"/></td>
                    <td><span class="link-accent">&#11088; <c:out value="${rating.rating}"/>/5</span></td>
                    <td><c:out value="${rating.feedback}"/></td>
                    <td><c:out value="${rating.ratingDate}"/></td>
                </tr>
            </c:forEach>
            <c:if test="${empty ratings}">
                <tr><td colspan="7" class="empty">No Ratings Available</td></tr>
            </c:if>
            </tbody>
        </table>
    </div>
</div>

<%@ include file="/WEB-INF/views/fragments/closeMain.jspf" %>
<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
