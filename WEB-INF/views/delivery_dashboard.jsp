<%@ include file="/WEB-INF/views/fragments/taglibs.jspf" %>
<c:set var="pageTitle" value="Delivery Dashboard | JanSEVA"/>
<c:set var="pageSubtitle" value="Delivery Agent Management Portal"/>
<%@ include file="/WEB-INF/views/fragments/htmlHead.jspf" %>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>
<%@ include file="/WEB-INF/views/fragments/deliverySidebar.jspf" %>

<div class="card">
    <h2>Welcome, <c:out value="${username}"/></h2>
    <p>Manage assigned deliveries and track completed ration distributions.</p>
</div>

<div class="stats-grid">
    <div class="stat-card">
        <i class="fa-solid fa-clipboard-list"></i>
        <h3>Assigned Orders</h3>
        <div class="stat"><c:out value="${assignedCount}"/></div>
    </div>
    <div class="stat-card">
        <i class="fa-solid fa-circle-check"></i>
        <h3>Completed Deliveries</h3>
        <div class="stat"><c:out value="${deliveredCount}"/></div>
    </div>
</div>

<div class="cards">
    <div class="module-card">
        <i class="fa-solid fa-truck-fast"></i>
        <h3>Assigned Orders</h3>
        <p>View and manage all assigned home delivery requests.</p>
        <a class="btn" href="${pageContext.request.contextPath}/delivery/assigned">View Assigned</a>
    </div>
    <div class="module-card">
        <i class="fa-solid fa-clock-rotate-left"></i>
        <h3>Delivery History</h3>
        <p>View previously completed delivery records.</p>
        <a class="btn" href="${pageContext.request.contextPath}/delivery/history">View History</a>
    </div>
</div>

<%@ include file="/WEB-INF/views/fragments/closeMain.jspf" %>
<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
