<%@ include file="/WEB-INF/views/fragments/taglibs.jspf" %>
<c:set var="pageTitle" value="Beneficiary Dashboard | JanSEVA"/>
<c:set var="pageSubtitle" value="Beneficiary Service Dashboard"/>
<%@ include file="/WEB-INF/views/fragments/htmlHead.jspf" %>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>
<%@ include file="/WEB-INF/views/fragments/beneficiarySidebar.jspf" %>

<div class="card">
    <h2>Welcome, <c:out value="${username}"/></h2>
    <p>Use the services below to manage your ration card, verification, slots and grievances.</p>
    <p><a class="btn" href="${pageContext.request.contextPath}/beneficiary/notifications">Notifications (<c:out value="${unreadNotifications}"/> unread)</a></p>
</div>

<div class="card">
    <h2>Ration Card Application Progress</h2>
    <c:choose>
        <c:when test="${rationCardEligible}">
            <div class="alert alert-success">All prerequisites are complete and approved. <a href="${pageContext.request.contextPath}/beneficiary/ration-card">Apply for ration card</a>.</div>
        </c:when>
        <c:otherwise>
            <div class="alert alert-error">Your ration card application is currently locked. Complete the checklist first:</div>
            <ul><c:forEach items="${rationCardBlockers}" var="blocker"><li><c:out value="${blocker}"/></li></c:forEach></ul>
            <a class="btn" href="${pageContext.request.contextPath}/beneficiary/ration-card">View Eligibility Checklist</a>
        </c:otherwise>
    </c:choose>
</div>

<div class="card">
    <h2>Recent Notifications</h2>
    <c:choose>
        <c:when test="${not empty notifications}">
            <div class="table-wrap"><table class="data-table"><thead><tr><th>Message</th><th>Date</th></tr></thead><tbody>
            <c:forEach items="${notifications}" var="notice"><tr><td><strong><c:out value="${notice.title}"/></strong><br/><c:out value="${notice.message}"/></td><td><c:out value="${notice.createdAt}"/></td></tr></c:forEach>
            </tbody></table></div>
        </c:when>
        <c:otherwise><p>No notifications yet.</p></c:otherwise>
    </c:choose>
</div>

<div class="cards">
    <div class="module-card">
        <i class="fa-solid fa-id-card"></i>
        <h3>Ration Card</h3>
        <p>View and manage ration card details.</p>
        <a class="btn" href="${pageContext.request.contextPath}/beneficiary/ration-card/status">View Status</a>
    </div>
    <div class="module-card">
        <i class="fa-solid fa-calendar-check"></i>
        <h3>Slot Booking</h3>
        <p>Book and track FPS slots.</p>
        <a class="btn" href="${pageContext.request.contextPath}/beneficiary/slots">Book Slot</a>
    </div>
    <div class="module-card">
        <i class="fa-solid fa-truck"></i>
        <h3>Home Delivery</h3>
        <p>Request and monitor delivery.</p>
        <a class="btn" href="${pageContext.request.contextPath}/beneficiary/transactions">Ration History</a>
    </div>
    <div class="module-card">
        <i class="fa-solid fa-circle-exclamation"></i>
        <h3>Grievances</h3>
        <p>Submit and track complaints.</p>
        <a class="btn" href="${pageContext.request.contextPath}/beneficiary/complaints/new">Raise Grievance</a>
    </div>
    <div class="module-card">
        <i class="fa-solid fa-shield-halved"></i>
        <h3>Verification</h3>
        <p>Manage Aadhaar and e-KYC.</p>
        <a class="btn" href="${pageContext.request.contextPath}/beneficiary/aadhaar">Upload Aadhaar</a>
    </div>
    <div class="module-card">
        <i class="fa-solid fa-star"></i>
        <h3>Feedback</h3>
        <p>Rate service experience.</p>
        <a class="btn" href="${pageContext.request.contextPath}/beneficiary/ratings">Give Feedback</a>
    </div>
</div>

<%@ include file="/WEB-INF/views/fragments/closeMain.jspf" %>
<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
