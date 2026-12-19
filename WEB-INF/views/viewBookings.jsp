<%@ include file="/WEB-INF/views/fragments/taglibs.jspf" %>
<c:set var="pageTitle" value="FPS Slot Booking Requests | JanSEVA"/>
<c:set var="pageSubtitle" value="FPS Slot Approval Portal"/>
<%@ include file="/WEB-INF/views/fragments/htmlHead.jspf" %>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>
<%@ include file="/WEB-INF/views/fragments/fpsSidebar.jspf" %>

<div class="card">
    <h2>Slot Booking Requests</h2>
    <%@ include file="/WEB-INF/views/fragments/messages.jspf" %>
    <div class="table-wrap">
        <table class="data-table">
            <thead>
            <tr>
                <th>ID</th>
                <th>Ration Card No</th>
                <th>Beneficiary</th>
                <th>Date</th>
                <th>Time</th>
                <th>Status</th>
                <th>Action</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="booking" items="${bookings}">
                <tr>
                    <td><c:out value="${booking.bookingId}"/></td>
                    <td>
                        <a class="link-accent"
                           href="${pageContext.request.contextPath}/fps/beneficiary?beneficiaryId=${booking.beneficiaryId}">
                            <c:out value="${empty booking.rationCardNo ? 'View Beneficiary' : booking.rationCardNo}"/>
                        </a>
                    </td>
                    <td><c:out value="${booking.beneficiaryName}"/></td>
                    <td><c:out value="${booking.bookingDate}"/></td>
                    <td><c:out value="${booking.timeSlot}"/></td>
                    <td>
                        <span class="badge badge-${fn:toLowerCase(booking.status)}">
                            <c:out value="${booking.status}"/>
                        </span>
                    </td>
                    <td>
                        <c:if test="${booking.status == 'PENDING'}">
                            <a class="btn btn-small"
                               href="${pageContext.request.contextPath}/fps/bookings/approve?id=${booking.bookingId}">Approve</a>
                            <a class="btn btn-small btn-danger"
                               href="${pageContext.request.contextPath}/fps/bookings/reject?id=${booking.bookingId}"
                               onclick="return confirm('Reject this slot booking?');">Reject</a>
                        </c:if>
                    </td>
                </tr>
            </c:forEach>
            <c:if test="${empty bookings}">
                <tr><td colspan="7" class="empty">No Slot Requests Available</td></tr>
            </c:if>
            </tbody>
        </table>
    </div>
</div>

<%@ include file="/WEB-INF/views/fragments/closeMain.jspf" %>
<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
