<%@ include file="/WEB-INF/views/fragments/taglibs.jspf" %>
<c:set var="pageTitle" value="Slot Booking Status | JanSEVA"/>
<c:set var="pageSubtitle" value="FPS Slot Booking Status"/>
<%@ include file="/WEB-INF/views/fragments/htmlHead.jspf" %>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>
<%@ include file="/WEB-INF/views/fragments/beneficiarySidebar.jspf" %>

<div class="card">
    <h2>Slot Booking Status</h2>
    <%@ include file="/WEB-INF/views/fragments/messages.jspf" %>
    <c:choose>
        <c:when test="${not empty slot}">
            <div class="table-wrap">
                <table class="data-table">
                    <tr><th>Booking ID</th><td><c:out value="${slot.bookingId}"/></td></tr>
                    <tr><th>FPS Dealer</th><td><c:out value="${slot.fpsName}"/></td></tr>
                    <tr><th>Booking Date</th><td><c:out value="${slot.bookingDate}"/></td></tr>
                    <tr><th>Time Slot</th><td><c:out value="${slot.timeSlot}"/></td></tr>
                    <tr>
                        <th>Status</th>
                        <td>
                            <span class="badge badge-${fn:toLowerCase(slot.status)}">
                                <c:out value="${slot.status}"/>
                            </span>
                        </td>
                    </tr>
                </table>
            </div>
        </c:when>
        <c:otherwise>
            <div class="empty">No Slot Booking Available</div>
            <div class="form-actions">
                <a class="btn" href="${pageContext.request.contextPath}/beneficiary/slots">Book Slot</a>
            </div>
        </c:otherwise>
    </c:choose>
</div>

<%@ include file="/WEB-INF/views/fragments/closeMain.jspf" %>
<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
