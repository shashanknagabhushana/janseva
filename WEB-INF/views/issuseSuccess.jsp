<%@ include file="/WEB-INF/views/fragments/taglibs.jspf" %>
<c:set var="pageTitle" value="Ration Issued Successfully | JanSEVA"/>
<c:set var="pageSubtitle" value="Monthly Ration Distribution Complete"/>
<%@ include file="/WEB-INF/views/fragments/htmlHead.jspf" %>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>
<%@ include file="/WEB-INF/views/fragments/fpsSidebar.jspf" %>

<div class="card success-page">
    <div class="success-icon"><i class="fa-solid fa-circle-check"></i></div>
    <h2>Ration Issued Successfully</h2>
    <p>The ration has been distributed successfully.</p>
    <p>Transaction has been recorded.</p>
    <p>Stock has been updated.</p>
    <c:if test="${not empty transactionId}">
        <p class="form-hint">Transaction ID: <strong><c:out value="${transactionId}"/></strong></p>
    </c:if>
    <div class="form-actions" style="justify-content: center;">
        <a class="btn" href="${pageContext.request.contextPath}/fps/bookings">Back To FPS Dashboard</a>
    </div>
</div>

<%@ include file="/WEB-INF/views/fragments/closeMain.jspf" %>
<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
