<%@ include file="/WEB-INF/views/fragments/taglibs.jspf" %>
<c:set var="pageTitle" value="Notifications | JanSEVA"/>
<c:set var="pageSubtitle" value="Beneficiary Messages and Application Updates"/>
<%@ include file="/WEB-INF/views/fragments/htmlHead.jspf" %>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>
<%@ include file="/WEB-INF/views/fragments/beneficiarySidebar.jspf" %>
<div class="card">
    <h2>All Notifications</h2>
    <c:choose>
        <c:when test="${not empty notifications}">
            <div class="table-wrap"><table class="data-table"><thead><tr><th>Title</th><th>Message</th><th>Date and Time</th></tr></thead><tbody>
            <c:forEach items="${notifications}" var="notice"><tr><td><c:out value="${notice.title}"/></td><td><c:out value="${notice.message}"/></td><td><c:out value="${notice.createdAt}"/></td></tr></c:forEach>
            </tbody></table></div>
        </c:when>
        <c:otherwise><p>No notifications available.</p></c:otherwise>
    </c:choose>
</div>
<%@ include file="/WEB-INF/views/fragments/closeMain.jspf" %>
<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
