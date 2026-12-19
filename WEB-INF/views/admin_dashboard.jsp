<%@ include file="/WEB-INF/views/fragments/taglibs.jspf" %>
<c:set var="pageTitle" value="Admin Dashboard | JanSEVA"/>
<c:set var="pageSubtitle" value="Administrator Management Portal"/>
<%@ include file="/WEB-INF/views/fragments/htmlHead.jspf" %>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>
<%@ include file="/WEB-INF/views/fragments/adminSidebar.jspf" %>

<div class="card">
    <h2>Welcome Administrator</h2>
    <p>Manage approvals, verification and public distribution operations.</p>
    <%@ include file="/WEB-INF/views/fragments/messages.jspf" %>
</div>

<div class="stats-grid">
    <a class="stat-card" style="text-decoration:none" href="${pageContext.request.contextPath}/admin/users/beneficiaries">
        <i class="fa-solid fa-users"></i>
        <h3>Pending Beneficiaries</h3>
        <div class="stat"><c:out value="${pendingBeneficiaries}"/></div>
    </a>
    <a class="stat-card" style="text-decoration:none" href="${pageContext.request.contextPath}/admin/users/fps">
        <i class="fa-solid fa-shop"></i>
        <h3>Pending FPS Dealers</h3>
        <div class="stat"><c:out value="${pendingFps}"/></div>
    </a>
    <a class="stat-card" style="text-decoration:none" href="${pageContext.request.contextPath}/admin/users/delivery">
        <i class="fa-solid fa-truck"></i>
        <h3>Pending Delivery Agents</h3>
        <div class="stat"><c:out value="${pendingDelivery}"/></div>
    </a>
    <a class="stat-card" style="text-decoration:none" href="${pageContext.request.contextPath}/admin/aadhaar">
        <i class="fa-solid fa-id-card"></i>
        <h3>Pending Aadhaar</h3>
        <div class="stat"><c:out value="${pendingAadhaar}"/></div>
    </a>
    <a class="stat-card" style="text-decoration:none" href="${pageContext.request.contextPath}/admin/ekyc">
        <i class="fa-solid fa-camera"></i>
        <h3>Pending e-KYC</h3>
        <div class="stat"><c:out value="${pendingEkyc}"/></div>
    </a>
    <a class="stat-card" style="text-decoration:none" href="${pageContext.request.contextPath}/admin/ration-cards">
        <i class="fa-solid fa-address-card"></i>
        <h3>Pending Ration Cards</h3>
        <div class="stat"><c:out value="${pendingRationCards}"/></div>
    </a>
    <a class="stat-card" style="text-decoration:none" href="${pageContext.request.contextPath}/admin/complaints">
        <i class="fa-solid fa-circle-exclamation"></i>
        <h3>Pending Complaints</h3>
        <div class="stat"><c:out value="${pendingComplaints}"/></div>
    </a>
    <div class="stat-card">
        <i class="fa-solid fa-box-open"></i>
        <h3>Pending Delivery Requests</h3>
        <div class="stat"><c:out value="${deliveryRequests}"/></div>
    </div>
</div>

<%@ include file="/WEB-INF/views/fragments/closeMain.jspf" %>
<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
