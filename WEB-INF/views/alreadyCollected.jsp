<%@ include file="/WEB-INF/views/fragments/taglibs.jspf" %>
<c:set var="pageTitle" value="Already Collected | JanSEVA"/>
<c:set var="pageSubtitle" value="Monthly Ration Already Collected"/>
<%@ include file="/WEB-INF/views/fragments/htmlHead.jspf" %>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>
<%@ include file="/WEB-INF/views/fragments/fpsSidebar.jspf" %>

<div class="card success-page">
    <div class="success-icon"><i class="fa-solid fa-triangle-exclamation"></i></div>
    <h2>Monthly Ration Already Collected</h2>
    <p>This beneficiary has already collected ration for this month.</p>
    <p class="form-hint">Each beneficiary is entitled to one ration collection per calendar month.</p>
    <div class="form-actions" style="justify-content: center;">
        <a class="btn" href="${pageContext.request.contextPath}/fps/bookings">Back</a>
    </div>
</div>

<%@ include file="/WEB-INF/views/fragments/closeMain.jspf" %>
<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
