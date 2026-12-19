<%@ include file="/WEB-INF/views/fragments/taglibs.jspf" %>
<c:set var="pageTitle" value="Book FPS Slot | JanSEVA"/>
<c:set var="pageSubtitle" value="Book Your FPS Distribution Slot"/>
<%@ include file="/WEB-INF/views/fragments/htmlHead.jspf" %>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>
<%@ include file="/WEB-INF/views/fragments/beneficiarySidebar.jspf" %>

<div class="card">
    <h2>Book FPS Slot</h2>
    <%@ include file="/WEB-INF/views/fragments/messages.jspf" %>
    <form action="${pageContext.request.contextPath}/beneficiary/slots" method="post"
          onsubmit="return validateForm()">
        <label for="fpsUserId">Select FPS Dealer</label>
        <select id="fpsUserId" name="fpsUserId" required>
            <option value="">Select FPS Dealer</option>
            <c:forEach var="fps" items="${fpsOptions}">
                <option value="${fps.userId}">
                    <c:out value="${fps.fullName}"/> (ID: <c:out value="${fps.userId}"/>)
                </option>
            </c:forEach>
        </select>
        <c:if test="${empty fpsOptions}">
            <div class="form-hint">No approved FPS dealer is available at the moment.</div>
        </c:if>

        <label for="bookingDate">Booking Date</label>
        <input type="date" id="bookingDate" name="bookingDate" required>

        <label for="timeSlot">Select Time Slot</label>
        <select id="timeSlot" name="timeSlot" required>
            <option value="">Select Slot</option>
            <c:forEach var="slot" items="${slots}">
                <option value="${slot}"><c:out value="${slot}"/></option>
            </c:forEach>
        </select>

        <button type="submit">Book Slot</button>
    </form>

    <div class="card">
        <h3>Slot Guidelines</h3>
        <p>&bull; Arrive 15 minutes before slot time</p>
        <p>&bull; Carry Aadhaar and Ration Card</p>
        <p>&bull; One booking per day</p>
        <p>&bull; Late arrivals may require rebooking</p>
    </div>
</div>

<script>
function validateForm() {
    var date = document.getElementById("bookingDate").value;
    if (!date) {
        return true;
    }
    var selected = new Date(date);
    var minimum = new Date();
    minimum.setHours(0, 0, 0, 0);
    minimum.setDate(minimum.getDate() + 1);
    if (selected < minimum) {
        alert("Booking date must be greater than today");
        return false;
    }
    return true;
}
window.onload = function () {
    var tomorrow = new Date();
    tomorrow.setDate(tomorrow.getDate() + 1);
    document.getElementById("bookingDate").min = tomorrow.toISOString().split("T")[0];
};
</script>

<%@ include file="/WEB-INF/views/fragments/closeMain.jspf" %>
<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
