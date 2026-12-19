<%@ include file="/WEB-INF/views/fragments/taglibs.jspf" %>
<c:set var="pageTitle" value="Delivery Requests | JanSEVA"/>
<c:set var="pageSubtitle" value="FPS Home Delivery Management Portal"/>
<%@ include file="/WEB-INF/views/fragments/htmlHead.jspf" %>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>
<%@ include file="/WEB-INF/views/fragments/fpsSidebar.jspf" %>

<div class="card">
    <h2>Home Delivery Requests</h2>
    <%@ include file="/WEB-INF/views/fragments/messages.jspf" %>
    <div class="table-wrap">
        <table class="data-table">
            <thead>
            <tr>
                <th>ID</th>
                <th>Ration Card</th>
                <th>Beneficiary</th>
                <th>Address</th>
                <th>Mobile</th>
                <th>Rice</th>
                <th>Wheat</th>
                <th>Sugar</th>
                <th>Kerosene</th>
                <th>Status</th>
                <th>Assign</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="delivery" items="${deliveryList}">
                <tr>
                    <td><c:out value="${delivery.deliveryId}"/></td>
                    <td><c:out value="${delivery.rationCardNo}"/></td>
                    <td><c:out value="${delivery.beneficiaryName}"/></td>
                    <td><c:out value="${delivery.deliveryAddress}"/></td>
                    <td><c:out value="${delivery.mobile}"/></td>
                    <td><c:out value="${delivery.riceQty}"/> KG</td>
                    <td><c:out value="${delivery.wheatQty}"/> KG</td>
                    <td><c:out value="${delivery.sugarQty}"/> KG</td>
                    <td><c:out value="${delivery.keroseneQty}"/> Ltr</td>
                    <td>
                        <span class="badge badge-${fn:toLowerCase(delivery.status)}">
                            <c:out value="${delivery.status}"/>
                        </span>
                    </td>
                    <td>
                        <c:choose>
                            <c:when test="${delivery.status == 'PENDING'}">
                                <a class="btn btn-small"
                                   href="${pageContext.request.contextPath}/fps/deliveries/assign?id=${delivery.deliveryId}">Assign</a>
                            </c:when>
                            <c:otherwise>
                                <span class="form-hint"><c:out value="${delivery.deliveryPersonName}"/></span>
                            </c:otherwise>
                        </c:choose>
                    </td>
                </tr>
            </c:forEach>
            <c:if test="${empty deliveryList}">
                <tr><td colspan="11" class="empty">No Delivery Requests Available</td></tr>
            </c:if>
            </tbody>
        </table>
    </div>
</div>

<%@ include file="/WEB-INF/views/fragments/closeMain.jspf" %>
<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
