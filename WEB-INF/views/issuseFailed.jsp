<%@ include file="/WEB-INF/views/fragments/taglibs.jspf" %>
<c:set var="pageTitle" value="Ration Issuance Failed | JanSEVA"/>
<c:set var="pageSubtitle" value="Ration Could Not Be Issued"/>
<%@ include file="/WEB-INF/views/fragments/htmlHead.jspf" %>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>
<%@ include file="/WEB-INF/views/fragments/fpsSidebar.jspf" %>

<div class="card success-page">
    <div class="success-icon"><i class="fa-solid fa-circle-xmark"></i></div>
    <h2>Ration Issuance Failed</h2>
    <div class="alert alert-error">
        <c:out value="${empty message ? 'Ration could not be issued. Please check the beneficiary eligibility and stock.' : message}"/>
    </div>
    <p class="form-hint">
        Verify that the beneficiary is approved, Aadhaar and e-KYC are approved, the ration card is valid,
        stock is sufficient, and no collection has been recorded for this month.
    </p>
    <div class="form-actions" style="justify-content: center;">
        <a class="btn" href="${pageContext.request.contextPath}/fps/bookings">Back To Slot Bookings</a>
        <a class="btn btn-secondary" href="${pageContext.request.contextPath}/fps/stock">View Stock</a>
    </div>
</div>

<%@ include file="/WEB-INF/views/fragments/closeMain.jspf" %>
<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
