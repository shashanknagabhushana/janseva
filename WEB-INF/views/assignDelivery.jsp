<%@ include file="/WEB-INF/views/fragments/taglibs.jspf" %>
<c:set var="pageTitle" value="Assign Delivery | JanSEVA"/>
<c:set var="pageSubtitle" value="Assign Delivery Agent"/>
<%@ include file="/WEB-INF/views/fragments/htmlHead.jspf" %>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>
<%@ include file="/WEB-INF/views/fragments/fpsSidebar.jspf" %>

<div class="card">
    <h2>Assign Delivery Person</h2>
    <%@ include file="/WEB-INF/views/fragments/messages.jspf" %>
    <form action="${pageContext.request.contextPath}/fps/deliveries/assign" method="post">
        <input type="hidden" name="deliveryId" value="${deliveryId}">

        <label for="deliveryPersonId">Select Delivery Person</label>
        <select id="deliveryPersonId" name="deliveryPersonId" required>
            <option value="">Choose Delivery Agent</option>
            <c:forEach var="agent" items="${deliveryPersons}">
                <option value="${agent.userId}">
                    <c:out value="${agent.fullName}"/> (ID: <c:out value="${agent.userId}"/>)
                </option>
            </c:forEach>
        </select>
        <c:if test="${empty deliveryPersons}">
            <div class="form-hint">No approved delivery agent is available at the moment.</div>
        </c:if>

        <button type="submit">Assign Delivery</button>
        <a class="btn btn-secondary" href="${pageContext.request.contextPath}/fps/deliveries">Cancel</a>
    </form>
</div>

<%@ include file="/WEB-INF/views/fragments/closeMain.jspf" %>
<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
