<%@ include file="/WEB-INF/views/fragments/taglibs.jspf" %>
<c:set var="pageTitle" value="FPS Dashboard | JanSEVA"/>
<c:set var="pageSubtitle" value="FPS Dealer Management Portal"/>
<%@ include file="/WEB-INF/views/fragments/htmlHead.jspf" %>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>
<%@ include file="/WEB-INF/views/fragments/fpsSidebar.jspf" %>

<div class="card">
    <h2>Welcome, <c:out value="${username}"/></h2>
    <p>Manage ration stock, monitor slot bookings, process delivery requests and track FPS operations efficiently.</p>
</div>

<div class="cards">
    <div class="module-card">
        <i class="fa-solid fa-boxes-stacked"></i>
        <h3>Manage Stock</h3>
        <p>Update and maintain available ration inventory.</p>
        <a class="btn" href="${pageContext.request.contextPath}/fps/stock/add">Add Stock</a>
        <a class="btn btn-secondary" href="${pageContext.request.contextPath}/fps/stock">View Stock</a>
    </div>
    <div class="module-card">
        <i class="fa-solid fa-calendar-check"></i>
        <h3>View Bookings</h3>
        <p>Check beneficiary slot reservations and verify eligibility.</p>
        <a class="btn" href="${pageContext.request.contextPath}/fps/bookings">Slot Bookings</a>
    </div>
    <div class="module-card">
        <i class="fa-solid fa-truck"></i>
        <h3>Delivery Requests</h3>
        <p>Handle home delivery requests and assign delivery agents.</p>
        <a class="btn" href="${pageContext.request.contextPath}/fps/deliveries">Delivery Requests</a>
    </div>
    <div class="module-card">
        <i class="fa-solid fa-chart-line"></i>
        <h3>Ration Distribution</h3>
        <p>Verify a beneficiary from the slot bookings list and issue monthly ration.</p>
        <a class="btn" href="${pageContext.request.contextPath}/fps/bookings">Verify Beneficiary</a>
    </div>
</div>

<%@ include file="/WEB-INF/views/fragments/closeMain.jspf" %>
<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
