<%@ include file="/WEB-INF/views/fragments/taglibs.jspf" %>
<c:set var="pageTitle" value="Delivery History | JanSEVA"/>
<c:set var="pageSubtitle" value="Delivery History Portal"/>
<%@ include file="/WEB-INF/views/fragments/htmlHead.jspf" %>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>
<%@ include file="/WEB-INF/views/fragments/deliverySidebar.jspf" %>

<div class="card">
    <h2>Completed Deliveries</h2>
    <%@ include file="/WEB-INF/views/fragments/messages.jspf" %>
    <div class="table-wrap">
        <table class="data-table">
            <thead>
            <tr>
                <th>ID</th>
                <th>Beneficiary</th>
                <th>Ration Card</th>
                <th>Address</th>
                <th>Rice</th>
                <th>Wheat</th>
                <th>Sugar</th>
                <th>Kerosene</th>
                <th>Delivered Date</th>
                <th>Status</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="delivery" items="${deliveryList}">
                <tr>
                    <td><c:out value="${delivery.deliveryId}"/></td>
                    <td><c:out value="${delivery.beneficiaryName}"/></td>
                    <td><c:out value="${delivery.rationCardNo}"/></td>
                    <td><c:out value="${delivery.deliveryAddress}"/></td>
                    <td><c:out value="${delivery.riceQty}"/> KG</td>
                    <td><c:out value="${delivery.wheatQty}"/> KG</td>
                    <td><c:out value="${delivery.sugarQty}"/> KG</td>
                    <td><c:out value="${delivery.keroseneQty}"/> Ltr</td>
                    <td><c:out value="${delivery.deliveredDate}"/></td>
                    <td>
                        <span class="badge badge-${fn:toLowerCase(delivery.status)}">
                            <c:out value="${delivery.status}"/>
                        </span>
                    </td>
                </tr>
            </c:forEach>
            <c:if test="${empty deliveryList}">
                <tr><td colspan="10" class="empty">No Delivery History Available</td></tr>
            </c:if>
            </tbody>
        </table>
    </div>
</div>

<%@ include file="/WEB-INF/views/fragments/closeMain.jspf" %>
<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
